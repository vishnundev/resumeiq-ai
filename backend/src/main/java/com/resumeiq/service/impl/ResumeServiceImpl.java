package com.resumeiq.service.impl;

import com.resumeiq.config.FileStorageConfig;
import com.resumeiq.dto.resume.ResumeDetailResponse;
import com.resumeiq.dto.resume.ResumeListResponse;
import com.resumeiq.dto.resume.ResumeUploadResponse;
import com.resumeiq.entity.Resume;
import com.resumeiq.entity.ResumeStatus;
import com.resumeiq.entity.User;
import com.resumeiq.exception.BadRequestException;
import com.resumeiq.exception.FileStorageException;
import com.resumeiq.exception.ResourceNotFoundException;
import com.resumeiq.mapper.ResumeMapper;
import com.resumeiq.repository.ResumeAnalysisRepository;
import com.resumeiq.repository.ResumeEnhancementRepository;
import com.resumeiq.repository.InterviewPrepRepository;
import com.resumeiq.repository.ResumeRepository;
import com.resumeiq.repository.UserRepository;
import com.resumeiq.service.ResumeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Service
public class ResumeServiceImpl implements ResumeService {

    private static final Logger log = LoggerFactory.getLogger(ResumeServiceImpl.class);

    private static final Set<String> ALLOWED_FILE_TYPES = Set.of(
            "application/pdf",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    );

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10 MB

    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;
    private final FileStorageConfig fileStorageConfig;
    private final ResumeMapper resumeMapper;
    private final ResumeAnalysisRepository analysisRepository;
    private final ResumeEnhancementRepository enhancementRepository;
    private final InterviewPrepRepository interviewPrepRepository;

    public ResumeServiceImpl(ResumeRepository resumeRepository,
                             UserRepository userRepository,
                             FileStorageConfig fileStorageConfig,
                             ResumeMapper resumeMapper,
                             ResumeAnalysisRepository analysisRepository,
                             ResumeEnhancementRepository enhancementRepository,
                             InterviewPrepRepository interviewPrepRepository) {
        this.resumeRepository = resumeRepository;
        this.userRepository = userRepository;
        this.fileStorageConfig = fileStorageConfig;
        this.resumeMapper = resumeMapper;
        this.analysisRepository = analysisRepository;
        this.enhancementRepository = enhancementRepository;
        this.interviewPrepRepository = interviewPrepRepository;
    }

    @Override
    @Transactional
    public ResumeUploadResponse uploadResume(MultipartFile file, String resumeTitle, Long userId) {
        validateFile(file);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        String originalFilename = file.getOriginalFilename();
        String fileExtension = getFileExtension(originalFilename);
        String storedFilename = UUID.randomUUID().toString() + fileExtension;
        String fileType = file.getContentType();
        long fileSize = file.getSize();

        // Save entity first to get the ID for the storage path
        Resume resume = Resume.builder()
                .user(user)
                .resumeTitle(resumeTitle.trim())
                .version(1)
                .originalFilename(originalFilename)
                .storedFilename(storedFilename)
                .filePath("") // Will be updated after file storage
                .fileType(fileType)
                .fileSize(fileSize)
                .status(ResumeStatus.UPLOADED)
                .build();

        resume = resumeRepository.save(resume);

        // Store file using path: uploads/{userId}/{resumeId}/storedFilename
        Path storagePath = fileStorageConfig.resolveResumeStoragePath(userId, resume.getId());
        Path targetLocation = storagePath.resolve(storedFilename);

        try {
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            // Clean up the saved entity on file storage failure
            resumeRepository.delete(resume);
            throw new FileStorageException("Failed to store file: " + originalFilename, e);
        }

        // Update file path after successful storage
        resume.setFilePath(targetLocation.toString());
        resume = resumeRepository.save(resume);

        log.info("Resume uploaded: id={}, title='{}', file='{}', userId={}",
                resume.getId(), resumeTitle, originalFilename, userId);

        return resumeMapper.toUploadResponse(resume);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ResumeListResponse> getResumes(Long userId, Pageable pageable, String search) {
        Page<Resume> resumes;

        if (search != null && !search.isBlank()) {
            resumes = resumeRepository.searchByUserIdAndQuery(userId, search.trim(), pageable);
        } else {
            resumes = resumeRepository.findAllByUserId(userId, pageable);
        }

        return resumes.map(resume -> {
            boolean hasAnalysis = resume.getStatus() == ResumeStatus.ANALYZED;
            return resumeMapper.toListResponse(resume, hasAnalysis);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public ResumeDetailResponse getResumeDetail(Long resumeId, Long userId) {
        Resume resume = findResumeByIdAndUserId(resumeId, userId);

        boolean hasAnalysis = analysisRepository.existsByResumeId(resumeId);
        boolean hasEnhancements = enhancementRepository.existsByResumeId(resumeId);
        boolean hasInterviewPrep = interviewPrepRepository.existsByResumeId(resumeId);

        return resumeMapper.toDetailResponse(resume, hasAnalysis, hasEnhancements, hasInterviewPrep);
    }

    @Override
    @Transactional(readOnly = true)
    public Resource downloadResume(Long resumeId, Long userId) {
        Resume resume = findResumeByIdAndUserId(resumeId, userId);
        return loadFileAsResource(resume);
    }

    @Override
    @Transactional(readOnly = true)
    public String getResumeContentType(Long resumeId, Long userId) {
        Resume resume = findResumeByIdAndUserId(resumeId, userId);
        return resume.getFileType();
    }

    @Override
    @Transactional
    public void deleteResume(Long resumeId, Long userId) {
        Resume resume = findResumeByIdAndUserId(resumeId, userId);

        resume.setDeleted(true);
        resume.setDeletedAt(LocalDateTime.now());
        resumeRepository.save(resume);

        log.info("Resume soft-deleted: id={}, userId={}", resumeId, userId);
    }

    private Resume findResumeByIdAndUserId(Long resumeId, Long userId) {
        return resumeRepository.findByIdAndUserId(resumeId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume", "id", resumeId));
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File must not be empty");
        }

        if (file.getOriginalFilename() == null || file.getOriginalFilename().isBlank()) {
            throw new BadRequestException("File must have a valid filename");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_FILE_TYPES.contains(contentType)) {
            throw new BadRequestException("Only PDF and DOCX files are allowed. Received: " + contentType);
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BadRequestException("File size exceeds the maximum allowed limit of 10MB");
        }
    }

    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf("."));
    }

    private Resource loadFileAsResource(Resume resume) {
        try {
            Path filePath = Path.of(resume.getFilePath());
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new FileStorageException("File not found or not readable: " + resume.getOriginalFilename());
            }

            return resource;
        } catch (MalformedURLException e) {
            throw new FileStorageException("File not found: " + resume.getOriginalFilename(), e);
        }
    }
}

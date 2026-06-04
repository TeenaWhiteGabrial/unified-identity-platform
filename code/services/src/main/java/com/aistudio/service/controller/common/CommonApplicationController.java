package com.aistudio.service.controller.common;

import com.aistudio.service.common.Result;
import com.aistudio.service.dto.request.ApplicationCreateRequest;
import com.aistudio.service.dto.response.ApplicationVO;
import com.aistudio.service.service.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Common Application Management")
@RestController
@RequestMapping("/common/application")
@RequiredArgsConstructor
public class CommonApplicationController {

    private final ApplicationService applicationService;

    @Operation(summary = "Application list")
    @GetMapping("/list")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public Result<List<ApplicationVO>> list() {
        return Result.success(applicationService.listApplications());
    }

    @Operation(summary = "Create application")
    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public Result<Long> create(@Valid @RequestBody ApplicationCreateRequest request) {
        return Result.success(applicationService.createApplication(request));
    }

    @Operation(summary = "Update application")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ApplicationCreateRequest request) {
        applicationService.updateApplication(id, request);
        return Result.success();
    }

    @Operation(summary = "Update application status")
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        applicationService.updateApplicationStatus(id, status);
        return Result.success();
    }
}

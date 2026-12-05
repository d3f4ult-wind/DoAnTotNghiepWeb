package vn.edu.hust.qlbh.errorlog;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import vn.edu.hust.qlbh.errorlog.ErrorLogService.ErrorLogDetail;
import vn.edu.hust.qlbh.errorlog.ErrorLogService.ErrorLogList;
import vn.edu.hust.qlbh.errorlog.ErrorLogService.ErrorLogSummary;

/**
 * API NHẬT KÝ LỖI – chỉ QUẢN TRỊ VIÊN (đường dẫn /api/admin/** đã khoá theo vai trò ADMIN trong SecurityConfig).
 *
 *   GET  /api/admin/errors?unresolvedOnly=true  danh sách lỗi (mới nhất trước) + số lỗi chưa xử lý
 *   GET  /api/admin/errors/{id}                 chi tiết + vết lỗi
 *   POST /api/admin/errors/{id}/resolve         body {"resolved": true} – đánh dấu đã xử lý (false = mở lại)
 */
@RestController
@RequestMapping("/api/admin/errors")
@RequiredArgsConstructor
public class ErrorLogController {

    private final ErrorLogService service;

    /** Body của POST .../resolve. resolved = null coi như true. */
    public record ResolveRequest(Boolean resolved) {
    }

    @GetMapping
    public ErrorLogList list(@RequestParam(defaultValue = "false") boolean unresolvedOnly) {
        return service.list(unresolvedOnly);
    }

    @GetMapping("/{id}")
    public ErrorLogDetail get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping("/{id}/resolve")
    public ErrorLogSummary resolve(@PathVariable Long id, @RequestBody(required = false) ResolveRequest req) {
        boolean resolved = req == null || req.resolved() == null || req.resolved();
        return service.markResolved(id, resolved);
    }
}

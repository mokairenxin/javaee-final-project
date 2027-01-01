package cn.campus.kit.controller;

import cn.campus.kit.common.PageResult;
import cn.campus.kit.common.Result;
import cn.campus.kit.dto.LoanAction;
import cn.campus.kit.dto.LoanQuery;
import cn.campus.kit.dto.LoanRemark;
import cn.campus.kit.dto.LoanRequest;
import cn.campus.kit.security.AdminOnly;
import cn.campus.kit.service.LoanService;
import cn.campus.kit.vo.LoanVO;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.OutputStream;

/** 学生与管理员共用的借还入口。身份、资源所有权和状态流转在服务层检查。 */
@RestController
@RequestMapping("/api/loans")
public class LoanController {
    private final LoanService service;

    @Autowired
    public LoanController(LoanService service) {
        this.service = service;
    }

    @GetMapping
    public Result<PageResult<LoanVO>> list(
            @Valid @ModelAttribute LoanQuery query,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.ok(service.list(query, pageNum, pageSize));
    }

    /** 仅导出当前用户筛选范围内的记录，忽略分页参数。 */
    @GetMapping("/export")
    public void export(@Valid @ModelAttribute LoanQuery query, HttpServletResponse response) throws IOException {
        byte[] workbook = service.export(query);
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=\"loans.xlsx\"");
        response.setContentLength(workbook.length);
        try (OutputStream stream = response.getOutputStream()) {
            stream.write(workbook);
        }
    }

    @PostMapping
    public Result<LoanVO> create(@Valid @RequestBody LoanRequest request) {
        return Result.ok(service.create(request));
    }

    @PutMapping("/{id}")
    public Result<LoanVO> edit(@PathVariable long id, @Valid @RequestBody LoanRequest request) {
        return Result.ok(service.edit(id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable long id) {
        service.delete(id);
        return Result.ok();
    }

    @AdminOnly
    @PutMapping("/{id}/approve")
    public Result<LoanVO> approve(@PathVariable long id, @Valid @RequestBody(required = false) LoanRemark body) {
        return apply(id, LoanAction.APPROVE, body);
    }

    @AdminOnly
    @PutMapping("/{id}/reject")
    public Result<LoanVO> reject(@PathVariable long id, @Valid @RequestBody LoanRemark body) {
        return apply(id, LoanAction.REJECT, body);
    }

    @PutMapping("/{id}/cancel")
    public Result<LoanVO> cancel(@PathVariable long id, @Valid @RequestBody(required = false) LoanRemark body) {
        return apply(id, LoanAction.CANCEL, body);
    }

    @PutMapping("/{id}/requestReturn")
    public Result<LoanVO> requestReturn(@PathVariable long id, @Valid @RequestBody(required = false) LoanRemark body) {
        return apply(id, LoanAction.REQUEST_RETURN, body);
    }

    @AdminOnly
    @PutMapping("/{id}/confirmReturn")
    public Result<LoanVO> confirmReturn(@PathVariable long id, @Valid @RequestBody(required = false) LoanRemark body) {
        return apply(id, LoanAction.CONFIRM_RETURN, body);
    }

    private Result<LoanVO> apply(long id, LoanAction action, LoanRemark body) {
        return Result.ok(service.act(id, action, body == null ? "" : body.text()));
    }
}

package com.xht.platform.controller.notice;

import com.xht.framework.common.domain.R;
import com.xht.framework.common.domain.response.PageResponse;
import com.xht.platform.common.audit.annotations.BLog;
import com.xht.platform.notice.domain.query.SysMessageInfoQuery;
import com.xht.platform.notice.domain.query.SysMessageQuery;
import com.xht.platform.notice.domain.response.SysMessageResponse;
import com.xht.platform.notice.domain.vo.MessageInfoVO;
import com.xht.platform.notice.domain.vo.MessagePageVO;
import com.xht.platform.notice.enums.MessageStarEnum;
import com.xht.platform.notice.enums.MessageTopEnum;
import com.xht.platform.notice.service.ISysMessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 描述 ： 系统管理-站内信
 *
 * @author xht
 **/
@Tag(name = "站内信")
@RestController
@RequestMapping("/sys/message")
@RequiredArgsConstructor
public class SysMessageController {

    private final ISysMessageService sysMessageService;

    /**
     * 全部已读(收件人侧)
     */
    @BLog(value = "站内信", description = "全部已读 (收件人侧)")
    @Operation(summary = "全部已读(收件人侧)")
    @PostMapping("/update/read")
    public R<Void> updateReadById() {
        sysMessageService.updateReadAll();
        return R.ok().build();
    }

    /**
     * 已读站内信(收件人侧)
     *
     * @param messageId 站内信ID
     */
    @BLog(value = "站内信", description = "已读站内信 (收件人侧)")
    @Operation(summary = "已读站内信(收件人侧)")
    @PostMapping("/update/read/{messageId}")
    public R<Void> updateReadById(@PathVariable Long messageId) {
        sysMessageService.updateReadById(messageId);
        return R.ok().build();
    }

    /**
     * 收藏站内信(收件人侧)
     *
     * @param messageId       站内信ID
     * @param messageStarEnum 站内信收藏枚举
     */
    @BLog(value = "站内信", description = "收藏站内信 (收件人侧)")
    @Operation(summary = "收藏站内信(收件人侧)")
    @PostMapping("/update/start/{messageId}/{start}")
    public R<Void> updateStartById(@PathVariable Long messageId, @PathVariable("start") MessageStarEnum messageStarEnum) {
        sysMessageService.updateStartById(messageId, messageStarEnum);
        return R.ok().build();
    }

    /**
     * 置顶站内信(收件人侧)
     *
     * @param messageId      站内信ID
     * @param messageTopEnum 站内信置顶枚举
     */
    @BLog(value = "站内信", description = "置顶站内信 (收件人侧)")
    @Operation(summary = "置顶站内信(收件人侧)")
    @PostMapping("/update/top/{messageId}/{top}")
    public R<Void> updateTopById(@PathVariable Long messageId, @PathVariable("top") MessageTopEnum messageTopEnum) {
        sysMessageService.updateTopById(messageId, messageTopEnum);
        return R.ok().build();
    }

    /**
     * 删除站内信(收件人侧)
     *
     * @param messageId 站内信ID
     */
    @BLog(value = "站内信", description = "删除站内信 (收件人侧)")
    @Operation(summary = "删除站内信(收件人侧)")
    @PostMapping("/update/remove/{messageId}")
    public R<Void> updateRemoveById(@PathVariable Long messageId) {
        sysMessageService.updateRemoveById(messageId);
        return R.ok().build();
    }

    /**
     * 撤回站内信(全部)
     *
     * @param messageId 站内信ID
     */
    @BLog(value = "站内信", description = "撤回站内信 (全部)")
    @Operation(summary = "撤回站内信(全部)")
    @PostMapping("/cancel/all/{messageId}")
    public R<Void> updateCancelAllById(@PathVariable Long messageId) {
        sysMessageService.updateCancelAllById(messageId);
        return R.ok().build();
    }

    /**
     * 撤回站内信 (对用户单一撤回)
     *
     * @param messageInfoId 站内信详情ID
     */
    @BLog(value = "站内信", description = "撤回站内信 (对用户单一撤回)")
    @Operation(summary = "撤回站内信 (对用户单一撤回)")
    @PostMapping("/cancel/single/{messageInfoId}")
    public R<Void> updateCancelSingleById(@PathVariable Long messageInfoId) {
        sysMessageService.updateCancelSingleByInfoId(messageInfoId);
        return R.ok().build();
    }

    /**
     * 查询站内信详情
     *
     * @param messageId 站内信ID
     */
    @Operation(summary = "查询站内信详情")
    @GetMapping("/get/{messageId}")
    public R<MessageInfoVO> findInfoByMessageId(@PathVariable Long messageId) {
        return R.ok().build(sysMessageService.findInfoByMessageId(messageId));
    }

    /**
     * 管理员分页查询站内信
     *
     * @param query 查询参数
     */
    @Operation(summary = "管理员分页查询站内信")
    @PostMapping("/admin/page")
    public R<PageResponse<SysMessageResponse>> findAdminPageList(@RequestBody SysMessageQuery query) {
        return R.ok().build(sysMessageService.findAdminPageList(query));
    }

    /**
     * 管理员分页查看站内信发送详情
     *
     * @param query 查询参数
     */
    @Operation(summary = "管理员分页查看站内信发送详情")
    @PostMapping("/admin/send/page")
    public R<MessagePageVO> findAdminSendPageList(@RequestBody SysMessageInfoQuery query) {
        return R.ok().build(sysMessageService.findAdminSendPageList(query));
    }

    /**
     * 分页查询我接收的站内信
     *
     * @param query 查询参数
     * @return 站内信分页列表
     */
    @Operation(summary = "分页查询我接收的站内信")
    @PostMapping("/my/page")
    public R<PageResponse<MessageInfoVO>> findMyPageList(@RequestBody SysMessageInfoQuery query) {
        return R.ok().build(sysMessageService.findMyPageList(query));
    }

}

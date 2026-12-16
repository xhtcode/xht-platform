<script setup lang="ts">
import { computed, ref } from 'vue'
import { Check, Refresh } from '@element-plus/icons-vue'
import { storeToRefs } from 'pinia'
import type { FormInstance, FormRules } from 'element-plus'
import { useMessage } from '@/hooks/use-message'
import { useUserStore } from '@/stores/modules/user.store'

defineOptions({
  name: 'ProfileIndex',
})

type TagType = 'primary' | 'success' | 'info' | 'warning' | 'danger'

const { userInfo, avatarUrl } = storeToRefs(useUserStore())

/**
 * 编辑表单引用
 */
const editFormRef = ref<FormInstance>()

/**
 * 可编辑表单数据（进入页面即以当前用户信息初始化）
 */
const editForm = ref({
  nickName: userInfo.value?.nickName || '',
  realName: userInfo.value?.realName || '',
  userMobile: userInfo.value?.userMobile || '',
  userEmail: userInfo.value?.userEmail || '',
})

/**
 * 表单校验规则
 */
const editFormRules: FormRules = {
  nickName: [{ required: true, message: '请输入用户昵称', trigger: 'blur' }],
  realName: [{ max: 20, message: '真实姓名不能超过 20 个字符', trigger: 'blur' }],
  userMobile: [{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }],
  userEmail: [{ type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }],
}

/**
 * 展示名称（昵称为空时回退用户名）
 */
const displayName = computed<string>(() => userInfo.value?.nickName || userInfo.value?.username || '未知用户')

/**
 * 账号状态映射（0-正常 1-未激活 2-禁用 3-锁定 4-过期）
 */
const userStatusMap: Record<number, { label: string; type: TagType }> = {
  0: { label: '正常', type: 'success' },
  1: { label: '未激活', type: 'info' },
  2: { label: '禁用', type: 'danger' },
  3: { label: '锁定', type: 'warning' },
  4: { label: '过期', type: 'info' },
}

/**
 * 当前用户状态标签（未匹配到映射时展示占位）
 */
const userStatusTag = computed<{ label: string; type: TagType }>(() => {
  const status = userInfo.value?.userStatus
  return (status !== undefined && userStatusMap[status]) || { label: '-', type: 'info' }
})

/**
 * 用户类型映射（1-管理员用户 2-商家用户 3-普通用户）
 */
const userTypeMap: Record<number, string> = {
  1: '管理员用户',
  2: '商家用户',
  3: '普通用户',
}

/**
 * 用户类型展示文本
 */
const userTypeText = computed<string>(() => userTypeMap[userInfo.value?.userType ?? -1] || '-')

/**
 * 保存资料（后端暂无更新接口，暂写回 store 保证页面与顶栏一致）
 */
const handleSave = () => {
  const currentUserInfo = userInfo.value
  if (!editFormRef.value || !currentUserInfo) {
    return
  }
  editFormRef.value
    .validate()
    .then(() => {
      currentUserInfo.nickName = editForm.value.nickName
      currentUserInfo.realName = editForm.value.realName
      currentUserInfo.userMobile = editForm.value.userMobile
      currentUserInfo.userEmail = editForm.value.userEmail
      useMessage().success('保存成功')
    })
    .catch(() => {})
}

/**
 * 重置为当前登录用户信息
 */
const handleReset = () => {
  editForm.value.nickName = userInfo.value?.nickName || ''
  editForm.value.realName = userInfo.value?.realName || ''
  editForm.value.userMobile = userInfo.value?.userMobile || ''
  editForm.value.userEmail = userInfo.value?.userEmail || ''
  editFormRef.value?.clearValidate()
}
</script>

<template>
  <div class="xht-layout-body profile-page">
    <!-- 左侧：个人名片 -->
    <div class="profile-card user-select-none">
      <!-- 头像加载失败时展示昵称首字，避免出现裂图 -->
      <el-avatar :src="avatarUrl" :size="100">{{ displayName.slice(0, 1) }}</el-avatar>
      <h2 class="profile-name">{{ displayName }}</h2>
      <el-divider />
      <el-descriptions :column="1" label-width="76px" class="w-full">
        <el-descriptions-item label="用户账号">{{ userInfo?.username || '-' }}</el-descriptions-item>
        <el-descriptions-item label="真实姓名">{{ userInfo?.realName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="手机号码">{{ userInfo?.userMobile || '-' }}</el-descriptions-item>
        <el-descriptions-item label="电子邮箱">{{ userInfo?.userEmail || '-' }}</el-descriptions-item>
        <el-descriptions-item label="用户类型">{{ userTypeText }}</el-descriptions-item>
        <el-descriptions-item label="账号状态">
          <el-tag :type="userStatusTag.type" size="small">{{ userStatusTag.label }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="账号来源">{{ userInfo?.dataSource || '-' }}</el-descriptions-item>
      </el-descriptions>
    </div>

    <!-- 右侧：基本资料表单 -->
    <div class="profile-form user-select-none">
      <h3 class="form-title">基本资料</h3>
      <el-form ref="editFormRef" :model="editForm" :rules="editFormRules" label-width="90px">
        <el-form-item label="用户昵称" prop="nickName">
          <el-input v-model="editForm.nickName" :maxlength="15" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="editForm.realName" :maxlength="20" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="手机号码" prop="userMobile">
          <el-input v-model="editForm.userMobile" :maxlength="11" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="电子邮箱" prop="userEmail">
          <el-input v-model="editForm.userEmail" :maxlength="50" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="用户账号">
          <el-input :model-value="userInfo?.username" disabled />
        </el-form-item>
        <el-form-item>
          <el-button :icon="Check" type="primary" @click="handleSave">保存</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.profile-page {
  display: flex;
  gap: 16px;
  align-items: flex-start;
  .profile-card {
    display: flex;
    flex-direction: column;
    align-items: center;
    width: 320px;
    padding: 24px;
    height: 100%;
    border: 1px solid var(--el-border-color-light);
    border-radius: 6px;
    .profile-name {
      margin: 12px 0 0;
      font-size: 18px;
      font-weight: 600;
      color: var(--el-text-color-primary);
    }
  }

  .profile-form {
    flex: 1;
    height: 100%;
    padding: 24px;
    border: 1px solid var(--el-border-color-light);
    border-radius: 6px;
    .form-title {
      margin: 0 0 20px;
      font-size: 16px;
      font-weight: 600;
      color: var(--el-text-color-primary);
    }
  }
}
</style>

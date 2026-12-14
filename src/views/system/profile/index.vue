<script setup lang="ts">
import { computed, ref } from 'vue'
import { Check, Refresh } from '@element-plus/icons-vue'
import { storeToRefs } from 'pinia'
import { useMessage } from '@/hooks/use-message'
import { useUserStore } from '@/stores/modules/user.store'

defineOptions({
  name: 'ProfileIndex',
})

const { userInfo, avatarUrl } = storeToRefs(useUserStore())

/**
 * 可编辑表单数据（进入页面即以当前用户信息初始化）
 */
const editForm = ref({
  nickName: userInfo.value?.nickName || '',
  userPhone: userInfo.value?.userPhone || '',
})

/**
 * 展示名称（昵称为空时回退用户名）
 */
const displayName = computed<string>(() => userInfo.value?.nickName || userInfo.value?.userName || '未知用户')

/**
 * 用户状态展示文本
 */
const userStatusText = computed<string>(() => {
  const status = userInfo.value?.userStatus
  if (status === 0 || status === '0') {
    return '正常'
  }
  if (status === 1 || status === '1') {
    return '未激活'
  }
  if (status === 2 || status === '2') {
    return '禁用'
  }
  if (status === 3 || status === '3') {
    return '锁定'
  }
  if (status === 4 || status === '4') {
    return '过期'
  }
  return '-'
})

/**
 * 保存资料（后端暂无更新接口，暂写回 store 保证页面与顶栏一致）
 */
const handleSave = () => {
  if (!userInfo.value) {
    return
  }
  userInfo.value.nickName = editForm.value.nickName
  userInfo.value.userPhone = editForm.value.userPhone
  useMessage().success('保存成功')
}

/**
 * 重置为当前登录用户信息
 */
const handleReset = () => {
  editForm.value.nickName = userInfo.value?.nickName || ''
  editForm.value.userPhone = userInfo.value?.userPhone || ''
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
        <el-descriptions-item label="用户账号">{{ userInfo?.userName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="账号状态">{{ userStatusText }}</el-descriptions-item>
        <el-descriptions-item label="用户类型">{{ userInfo?.userType || '-' }}</el-descriptions-item>
        <el-descriptions-item label="所属部门">{{ userInfo?.deptName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="注册日期">{{ userInfo?.registerDate || '-' }}</el-descriptions-item>
      </el-descriptions>
    </div>

    <!-- 右侧：基本资料表单 -->
    <div class="profile-form user-select-none">
      <h3 class="form-title">基本资料</h3>
      <el-form :model="editForm" label-width="90px">
        <el-form-item label="用户昵称">
          <el-input v-model="editForm.nickName" :maxlength="15" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="手机号码">
          <el-input v-model="editForm.userPhone" :maxlength="11" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="用户账号">
          <el-input :model-value="userInfo?.userName" disabled />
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
}

.profile-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 320px;
  padding: 24px;
  border: 1px solid var(--el-border-color-light);
  border-radius: 6px;
}

.profile-name {
  margin: 12px 0 0;
  font-size: 18px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.profile-form {
  flex: 1;
  padding: 24px;
  border: 1px solid var(--el-border-color-light);
  border-radius: 6px;
}

.form-title {
  margin: 0 0 20px;
  font-size: 16px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}
</style>

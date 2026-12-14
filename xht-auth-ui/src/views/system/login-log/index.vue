<script lang="ts" setup>
import type { LoginLogResponseType } from '@/service/model/api.model'
import { getUserLoginLog } from '@/service/api/auth.api'

defineOptions({ name: 'LoginLogIndex' })

const loginLogList = ref<LoginLogResponseType[]>([])
const loadingStatus = ref<boolean>(false)

/**
 * 获取登录状态展示文本
 * @param loginStatus 登录状态：0-其他 1-正常 2-错误
 */
const getLoginStatusText = (loginStatus: number): string => {
  if (loginStatus === 1) {
    return '登录成功'
  }
  if (loginStatus === 2) {
    return '登录失败'
  }
  return '其他'
}

/**
 * 获取登录状态对应的标签类型
 * @param loginStatus 登录状态：0-其他 1-正常 2-错误
 */
const getLoginStatusTagType = (loginStatus: number): 'success' | 'danger' | 'info' => {
  if (loginStatus === 1) {
    return 'success'
  }
  if (loginStatus === 2) {
    return 'danger'
  }
  return 'info'
}

/**
 * 获取登录类型展示文本
 * @param loginType 登录类型编码：password-密码登录 phone-手机号登录
 */
const getLoginTypeText = (loginType: string): string => {
  if (loginType === 'password') {
    return '密码登录'
  }
  if (loginType === 'phone') {
    return '手机号登录'
  }
  return loginType
}

/**
 * 查询当前用户最近10条登录日志
 */
const findLoginLogList = () => {
  loadingStatus.value = true
  getUserLoginLog()
    .then(({ data }) => {
      loginLogList.value = (data as unknown as LoginLogResponseType[]) || []
    })
    .catch((error) => {
      console.error('查询登录日志失败:', error)
    })
    .finally(() => {
      loadingStatus.value = false
    })
}

onMounted(() => {
  findLoginLogList()
})
</script>

<template>
  <div class="xht-layout-body">
    <el-table :data="loginLogList" v-loading="loadingStatus" stripe border>
      <el-table-column label="登录时间" prop="loginTime" min-width="170" show-overflow-tooltip />
      <el-table-column label="登录类型" prop="loginType" min-width="110">
        <template #default="{ row }">
          {{ getLoginTypeText(row.loginType) }}
        </template>
      </el-table-column>
      <el-table-column label="登录IP" prop="loginIp" min-width="140" show-overflow-tooltip />
      <el-table-column label="登录状态" prop="loginStatus" min-width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="getLoginStatusTagType(row.loginStatus)">{{ getLoginStatusText(row.loginStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="失败原因" prop="loginFailReason" min-width="160" show-overflow-tooltip>
        <template #default="{ row }">
          {{ row.loginFailReason || '-' }}
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<style lang="scss" scoped></style>

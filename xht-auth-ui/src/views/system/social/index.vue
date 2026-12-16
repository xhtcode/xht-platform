<script setup lang="ts">
import { useMessage } from '@/hooks/use-message.ts'
import { getCurrentAuthorizationConsent, revokeCurrentAuthorizationConsent } from '@/service/api/idp.user.api.ts'
import type { IdpAuthorizationConsentResponse } from '@/service/model/idp.user.model.ts'

defineOptions({
  name: 'SocialIndex',
})

/**
 * 当前用户已授权的授权记录列表
 */
const consentList = ref<IdpAuthorizationConsentResponse[]>([])

/**
 * 列表加载状态
 */
const loadingStatus = ref<boolean>(false)

/**
 * 授权范围描述映射（与后端授权确认页描述保持一致）
 */
const scopeDescMap: Record<string, string> = {
  profile: '访问你的基本资料',
  user_info: '访问你的基本资料',
  email: '访问你的邮箱地址',
  phone: '访问你的手机号',
  address: '访问你的地址信息',
  openid: '身份标识（OpenID）',
}

/**
 * 格式化授权范围展示文本（去除 SCOPE_ 前缀后映射，未匹配的原样展示）
 *
 * @param authority 授权范围编码
 */
const formatScopeDesc = (authority: string): string => {
  const scope = authority.replace(/^SCOPE_/i, '')
  return scopeDescMap[scope] || scope
}

/**
 * 查询当前登录用户的授权记录
 */
const handleQuery = () => {
  loadingStatus.value = true
  getCurrentAuthorizationConsent()
    .then((res) => {
      consentList.value = res.data || []
    })
    .catch(() => {})
    .finally(() => {
      loadingStatus.value = false
    })
}

/**
 * 取消对授权记录的授权
 *
 * @param id         授权记录id
 * @param clientName 客户端名称（用于确认提示）
 */
const handleRevoke = (id: ModeIdType, clientName: string) => {
  ElMessageBox.confirm(`确定取消「${clientName}」的授权吗？取消后该应用将无法访问你的信息。`, '取消授权', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(() => revokeCurrentAuthorizationConsent(id))
    .then(() => {
      useMessage().success('取消授权成功')
      handleQuery()
    })
    .catch(() => {})
}

onMounted(() => {
  handleQuery()
})
</script>

<template>
  <div class="xht-layout-body">
    <div class="h-full flex flex-col">
      <el-table v-loading="loadingStatus" :data="consentList" row-key="id" border empty-text="暂未授权任何授权记录" class="flex-1">
        <xht-column-index type="step" />
        <el-table-column label="客户端标识" prop="registeredClientId" align="center" width="180" show-overflow-tooltip />
        <el-table-column label="应用名称" prop="registeredClientName" align="center" width="180" show-overflow-tooltip />
        <el-table-column label="授权范围" prop="authorities" align="center" min-width="260">
          <template #default="{ row }">
            <div v-if="row.authorities?.length">
              <el-space wrap class="flex-center">
                <el-tag v-for="authority in row.authorities" :key="authority" size="small" effect="dark" type="primary">
                  {{ formatScopeDesc(authority) }}
                </el-tag>
              </el-space>
            </div>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="授权时间" prop="createTime" align="center" width="180" />
        <el-table-column label="操作" align="center" width="120">
          <template #default="{ row }">
            <el-button link type="danger" @click="handleRevoke(row.id, row.registeredClientName || row.registeredClientId)">取消授权</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<style lang="scss" scoped></style>

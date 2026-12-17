<script lang="ts" setup>
import type { IdpLoginLogQueryRequest, IdpLoginLogResponse } from '@/service/model/idp.user.model.ts'
import XhtPagination from '@/components/xht-pagination/index.vue'
import { useMessage } from '@/hooks/use-message.ts'
import { getCurrentUserLoginLogs } from '@/service/api/idp.user.api.ts'

defineOptions({ name: 'LoginLogIndex' })

const queryParams = ref<IdpLoginLogQueryRequest>({
  current: 1,
  size: 20,
})
const state = ref<PageResponse<IdpLoginLogResponse>>({
  current: 0,
  size: 0,
  pages: 0,
  total: 0,
  records: [],
})
const loadingStatus = ref<boolean>(false)
/**
 * 查询当前用户最近10条登录日志
 */
const handlePageQuery = () => {
  loadingStatus.value = true
  getCurrentUserLoginLogs(queryParams.value)
    .then((res) => {
      if (res.data) {
        state.value = res.data
      }
    })
    .finally(() => {
      loadingStatus.value = false
    })
}
/**
 * 格式化登录状态
 * @param row
 */
const formatLoginStatus = (row: IdpLoginLogResponse) => {
  let type: any
  let message: string
  switch (row.loginStatus) {
    case 1:
      type = 'success'
      message = '成功'
      break
    case 0:
      message = '失败'
      type = 'error'
      break
    case 2:
      message = '登出'
      type = 'info'
      break
    default:
      type = 'primary'
      message = '其他'
  }
  return h(ElTag, { type: type, onClick: () => showMessage(row) }, { default: () => message })
}
const showMessage = (row: IdpLoginLogResponse) => {
  if (row.loginStatus === 0) {
    useMessage().error(row.resultMsg || '登录错误')
  }
}

onMounted(() => {
  handlePageQuery()
})
</script>

<template>
  <div class="xht-layout-body">
    <div class="h-full flex flex-col">
      <el-table v-loading="loadingStatus" :data="state.records" row-key="id" border empty-text="暂无匹配数据 🔍 试试调整筛选条件吧！" class="flex-1">
        <xht-column-index :current="queryParams.current" :size="queryParams.size" />
        <el-table-column label="登录账号" prop="userName" align="center" width="120" />
        <el-table-column label="登录类型" prop="loginType" align="center" width="100" />
        <el-table-column label="登录IP" prop="loginIp" align="center" width="160" />
        <el-table-column label="登录时间" prop="loginTime" align="center" width="180" />
        <el-table-column label="客户端标识" prop="userAgent" align="center" show-overflow-tooltip />
        <el-table-column label="登录状态" prop="loginStatus" align="center" width="100">
          <template #default="{ row }">
            <component :is="formatLoginStatus(row)"></component>
          </template>
        </el-table-column>
      </el-table>
      <xht-pagination
        v-model:current-page="queryParams.current"
        v-model:page-size="queryParams.size"
        :page-count="state.pages"
        :total="state.total"
        @pagination="handlePageQuery"
      />
    </div>
  </div>
</template>

<style lang="scss" scoped></style>

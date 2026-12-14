/**
 * 服务协议确认弹窗
 *
 * 未勾选协议时点击登录触发，参考腾讯云交互：
 * 用户选择「同意并继续」则视为勾选协议并继续登录；选择「不同意」则终止本次登录。
 * @returns 是否同意协议
 */
export const confirmAgreement = (): Promise<boolean> => {
  return new Promise((resolve) => {
    ElMessageBox.confirm('为了更好地保障您的合法权益，请阅读并同意以下协议《服务协议》《隐私政策》', '服务协议及隐私保护', {
      confirmButtonText: '同意并继续',
      cancelButtonText: '不同意',
      type: 'warning',
      closeOnClickModal: false,
    })
      .then(() => resolve(true))
      .catch(() => resolve(false))
  })
}

-- =====================================================================
-- PKCE 公共客户端初始化：xht-admin（后台管理前端 SPA）
-- 用途：授权码模式 + PKCE（client_authentication_methods = none）
-- 说明：
--   1. client_secret 列为 NOT NULL，public 客户端虽不参与认证仍需占位值；
--   2. id 为显式主键（无自增），若 id=2 已被占用请自行调整；
--   3. redirect_uris 必须与前端 .env 的 VITE_OAUTH2_REDIRECT_URI 完全一致；
--   4. 同意页所需客户端信息与 scope 由 idp_registered_client.scopes 提供，
--      不依赖 sys_oauth2_scope / sys_oauth2_client_scope 扩展表。
-- 执行库：xht_platform
-- =====================================================================

INSERT INTO `idp_registered_client`
    (`id`, `client_id`, `client_id_issued_at`, `client_secret`, `client_secret_expires_at`, `client_name`,
     `client_authentication_methods`, `authorization_grant_types`, `redirect_uris`, `post_logout_redirect_uris`,
     `scopes`, `access_token_validity`, `refresh_token_validity`, `additional_information`, `auto_approve`, `remark`,
     `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`)
VALUES
    (2, 'xht-admin', NOW(), '5ebe2294ecd0e0f08eab7690d2a6ee69', NULL, '后台管理前端',
     '["none"]',
     '["authorization_code","refresh_token"]',
     '["http://localhost:3000/oauth2/callback","http://www.xht.com:3000/oauth2/callback"]',
     NULL,
     '["openid","profile"]',
     10000, 10000, '{}', 0, 'PKCE 公共客户端（SPA 授权码模式，密钥仅占位）',
     0, 'admin', NOW(), 'admin', NOW());

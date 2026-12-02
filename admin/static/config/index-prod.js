/**
 * 生产环境
 */
;(function () {
  window.SITE_CONFIG = {};

  // api接口请求地址
  window.SITE_CONFIG['baseUrl'] = 'https://spjygjadmin.xianmxkj.com/sqx_fast';
  
  // cdn地址 = 域名 + 版本号
  // 必须用绝对路径 `/`，不能用 `./`：路由为 history 时，嵌套页面下相对路径会解析成 /xxx/vue/static/... 导致图片/js 404
  window.SITE_CONFIG['domain']  = '/';
  window.SITE_CONFIG['version'] = '';   // 版本号(年月日时分)，打包时由 gulp 替换为 vue
  window.SITE_CONFIG['cdnUrl']  = window.SITE_CONFIG.domain + window.SITE_CONFIG.version;
})();

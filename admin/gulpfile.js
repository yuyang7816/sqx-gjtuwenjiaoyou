var gulp = require('gulp');
var concat = require('gulp-concat');
var replace = require('gulp-replace');
var del = require('del');
var childProcess = require('child_process');

// del@6 对绝对路径默认不生效，统一用相对项目根的路径
var distPath = 'dist';
var version = 'vue';
var versionPath = distPath + '/' + version;
var env = ''; // 运行环境

// 编译
gulp.task('build', function (done) {
  var child = childProcess.spawn(process.execPath, ['build/build.js'], {
    stdio: 'inherit',
    env: process.env
  });
  child.on('exit', function (code) {
    done(code === 0 ? undefined : new Error('build failed with code ' + code));
  });
});

// 创建版本号目录
gulp.task('create:versionCatalog', function () {
  return gulp.src(distPath + '/static/**/*')
    .pipe(gulp.dest(versionPath + '/static/'));
});

// 替换${versionPath}/static/js/manifest.js window.SITE_CONFIG.cdnUrl占位变量
gulp.task('replace:cdnUrl', function () {
  return gulp.src(versionPath + '/static/js/manifest.js')
    .pipe(replace(new RegExp('"' + require('./config').build.assetsPublicPath + '"', 'g'), 'window.SITE_CONFIG.cdnUrl + "/"'))
    .pipe(gulp.dest(versionPath + '/static/js/'));
});

// 替换${versionPath}/static/config/index-${env}.js window.SITE_CONFIG['version']配置变量
gulp.task('replace:version', function () {
  return gulp.src(versionPath + '/static/config/index-' + env + '.js')
    .pipe(replace(/window.SITE_CONFIG\['version'\] = '.*'/g, "window.SITE_CONFIG['version'] = '" + version + "'"))
    .pipe(gulp.dest(versionPath + '/static/config/'));
});

// 合并${versionPath}/static/config/[index-${env}, init].js 至 ${distPath}/config/index.js
gulp.task('concat:config', function () {
  return gulp.src([
    versionPath + '/static/config/index-' + env + '.js',
    versionPath + '/static/config/init.js'
  ])
    .pipe(concat('index.js'))
    .pipe(gulp.dest(distPath + '/config/'));
});

// Element 图标字体：CSS 在 vue/static/css/，字体在 vue/static/fonts/
// 统一改成相对 CSS 的 ../fonts/（与 peiwan ExtractTextPlugin publicPath: '../../' 一致）
// 不要用 /vue/static/ 绝对路径：挂子目录或网关改写时绝对路径会 404，图标空白
gulp.task('fix:cssAssetPaths', function () {
  return gulp.src(versionPath + '/static/css/*.css')
    .pipe(replace(/url\(\s*(['"]?)(?:\.\.\/)+static\/(fonts|img|media)\//g, 'url($1../$2/'))
    .pipe(replace(/url\(\s*(['"]?)(?:\.\/)?static\/(fonts|img|media)\//g, 'url($1../$2/'))
    .pipe(replace(/url\(\s*(['"]?)\.\.\/\.\.\/(fonts|img|media)\//g, 'url($1../$2/'))
    .pipe(replace(/url\(\s*(['"]?)\.\.\/(fonts|img|media)\//g, 'url($1../$2/'))
    .pipe(gulp.dest(versionPath + '/static/css/'));
});

// 清空
gulp.task('clean', function () {
  return del([versionPath], { force: true });
});

gulp.task('default', gulp.series(
  'clean',
  function setEnv (done) {
    env = process.env.npm_config_qa ? 'qa' : process.env.npm_config_uat ? 'uat' : 'prod';
    done();
  },
  'build',
  'create:versionCatalog',
  'replace:cdnUrl',
  'replace:version',
  'fix:cssAssetPaths',
  'concat:config',
  function cleanup (done) {
    // 相对路径才能被 del@6 正确匹配；force 防止偶发权限/锁定导致残留
    del([distPath + '/static', versionPath + '/static/config'], { force: true }).then(function (deleted) {
      console.log('[gulp] cleaned:', deleted.length ? deleted.join(', ') : '(nothing)');
      done();
    }).catch(done);
  }
));

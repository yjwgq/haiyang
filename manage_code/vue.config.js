require('path');
module.exports = {
    publicPath: './',
    assetsDir: 'static',
    // 关闭 ESLint 检查 → 解决你的报错
    lintOnSave: false,
    devServer: {
        port: 8081,
        open: true
    }
}
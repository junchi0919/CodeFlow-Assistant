document.addEventListener('DOMContentLoaded', function() {
    const codeDisplay = document.getElementById('codeDisplay');
    const copyBtn = document.getElementById('copyBtn');
    const status = document.getElementById('status');

    // 面板一打开，就去 storage 里拿最新的验证码
    chrome.storage.local.get(['latestCode'], function(result) {
        if (result.latestCode) {
            codeDisplay.textContent = result.latestCode;
            status.textContent = "✨ 随时可以复制";
        }
    });

    // 点击复制按钮
    copyBtn.addEventListener('click', function() {
        const code = codeDisplay.textContent;
        if (code && code !== '----') {
            // 调用浏览器的剪贴板 API
            navigator.clipboard.writeText(code).then(() => {
                copyBtn.textContent = "✔️ 复制成功！";
                copyBtn.style.background = "#0dcaf0"; // 变成亮蓝色
                
                // 1.5 秒后变回原样
                setTimeout(() => {
                    copyBtn.textContent = "一键复制";
                    copyBtn.style.background = "#198754";
                }, 1500);
            });
        }
    });
});
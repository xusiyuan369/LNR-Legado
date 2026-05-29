/**
 * LNR-Legado 段评脚本
 * 用于在 WebView 中实现 SVG 生成、坐标定位、点击浮层
 */

(function() {
    'use strict';

    // 段评配置
    const CONFIG = {
        COMMENT_ICON_SIZE: 16,
        COMMENT_ICON_COLOR: '#FF6B6B',
        COMMENT_PANEL_WIDTH: 300,
        COMMENT_PANEL_MAX_HEIGHT: 400,
        COMMENT_PANEL_BACKGROUND: '#FFFFFF',
        COMMENT_PANEL_SHADOW: '0 2px 10px rgba(0,0,0,0.2)',
        COMMENT_PANEL_BORDER_RADIUS: 8,
        ANIMATION_DURATION: 300
    };

    // 段评数据存储
    let paragraphComments = {};
    let activePanel = null;

    /**
     * 初始化段评系统
     */
    function initParagraphComments() {
        // 注入样式
        injectStyles();

        // 监听页面加载
        if (document.readyState === 'loading') {
            document.addEventListener('DOMContentLoaded', setupParagraphs);
        } else {
            setupParagraphs();
        }
    }

    /**
     * 注入 CSS 样式
     */
    function injectStyles() {
        const style = document.createElement('style');
        style.textContent = `
            .lnr-paragraph-wrapper {
                position: relative;
                display: inline;
                cursor: pointer;
            }

            .lnr-comment-icon {
                position: absolute;
                right: -20px;
                top: 50%;
                transform: translateY(-50%);
                width: ${CONFIG.COMMENT_ICON_SIZE}px;
                height: ${CONFIG.COMMENT_ICON_SIZE}px;
                cursor: pointer;
                opacity: 0.7;
                transition: opacity ${CONFIG.ANIMATION_DURATION}ms ease;
                z-index: 10;
            }

            .lnr-comment-icon:hover {
                opacity: 1;
            }

            .lnr-comment-panel {
                position: fixed;
                width: ${CONFIG.COMMENT_PANEL_WIDTH}px;
                max-height: ${CONFIG.COMMENT_PANEL_MAX_HEIGHT}px;
                background: ${CONFIG.COMMENT_PANEL_BACKGROUND};
                box-shadow: ${CONFIG.COMMENT_PANEL_SHADOW};
                border-radius: ${CONFIG.COMMENT_PANEL_BORDER_RADIUS}px;
                padding: 12px;
                z-index: 1000;
                overflow-y: auto;
                animation: lnr-slide-in ${CONFIG.ANIMATION_DURATION}ms ease;
            }

            @keyframes lnr-slide-in {
                from {
                    opacity: 0;
                    transform: translateY(-10px);
                }
                to {
                    opacity: 1;
                    transform: translateY(0);
                }
            }

            .lnr-comment-header {
                display: flex;
                justify-content: space-between;
                align-items: center;
                margin-bottom: 8px;
                padding-bottom: 8px;
                border-bottom: 1px solid #eee;
            }

            .lnr-comment-title {
                font-size: 14px;
                font-weight: bold;
                color: #333;
            }

            .lnr-comment-close {
                cursor: pointer;
                font-size: 18px;
                color: #999;
                background: none;
                border: none;
                padding: 0;
                width: 24px;
                height: 24px;
                display: flex;
                align-items: center;
                justify-content: center;
            }

            .lnr-comment-close:hover {
                color: #333;
            }

            .lnr-comment-list {
                list-style: none;
                padding: 0;
                margin: 0;
            }

            .lnr-comment-item {
                padding: 8px 0;
                border-bottom: 1px solid #f0f0f0;
            }

            .lnr-comment-item:last-child {
                border-bottom: none;
            }

            .lnr-comment-author {
                font-size: 12px;
                color: #666;
                margin-bottom: 4px;
            }

            .lnr-comment-text {
                font-size: 14px;
                color: #333;
                line-height: 1.5;
            }

            .lnr-comment-time {
                font-size: 11px;
                color: #999;
                margin-top: 4px;
            }

            .lnr-comment-input-area {
                margin-top: 12px;
                padding-top: 12px;
                border-top: 1px solid #eee;
            }

            .lnr-comment-input {
                width: 100%;
                padding: 8px;
                border: 1px solid #ddd;
                border-radius: 4px;
                font-size: 14px;
                resize: vertical;
                min-height: 60px;
                box-sizing: border-box;
            }

            .lnr-comment-submit {
                margin-top: 8px;
                padding: 6px 16px;
                background: #4CAF50;
                color: white;
                border: none;
                border-radius: 4px;
                cursor: pointer;
                font-size: 14px;
            }

            .lnr-comment-submit:hover {
                background: #45a049;
            }

            .lnr-comment-count {
                font-size: 11px;
                color: ${CONFIG.COMMENT_ICON_COLOR};
                text-align: center;
                margin-top: 2px;
            }
        `;
        document.head.appendChild(style);
    }

    /**
     * 设置段落
     */
    function setupParagraphs() {
        // 获取所有段落
        const paragraphs = document.querySelectorAll('p, .content-paragraph, [data-paragraph]');

        paragraphs.forEach((paragraph, index) => {
            if (paragraph.querySelector('.lnr-paragraph-wrapper')) return;

            // 包装段落
            const wrapper = document.createElement('span');
            wrapper.className = 'lnr-paragraph-wrapper';
            wrapper.dataset.paragraphIndex = index;

            // 创建 SVG 评论图标
            const icon = createCommentIcon(index);
            wrapper.appendChild(icon);

            // 将段落内容放入包装器
            while (paragraph.firstChild) {
                wrapper.appendChild(paragraph.firstChild);
            }
            paragraph.appendChild(wrapper);

            // 加载该段落的评论
            loadComments(index);
        });
    }

    /**
     * 创建 SVG 评论图标
     */
    function createCommentIcon(paragraphIndex) {
        const svgNS = 'http://www.w3.org/2000/svg';

        const container = document.createElement('div');
        container.style.cssText = `
            position: absolute;
            right: -25px;
            top: 50%;
            transform: translateY(-50%);
            display: flex;
            flex-direction: column;
            align-items: center;
        `;

        // 创建 SVG 图标
        const svg = document.createElementNS(svgNS, 'svg');
        svg.setAttribute('width', CONFIG.COMMENT_ICON_SIZE);
        svg.setAttribute('height', CONFIG.COMMENT_ICON_SIZE);
        svg.setAttribute('viewBox', '0 0 24 24');
        svg.classList.add('lnr-comment-icon');

        // 评论气泡路径
        const path = document.createElementNS(svgNS, 'path');
        path.setAttribute('d', 'M20 2H4c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h14l4 4V4c0-1.1-.9-2-2-2zm0 15.17L18.83 16H4V4h16v13.17zM7 9h2v2H7zm4 0h2v2h-2zm4 0h2v2h-2z');
        path.setAttribute('fill', CONFIG.COMMENT_ICON_COLOR);

        svg.appendChild(path);

        // 评论数量
        const count = document.createElement('div');
        count.className = 'lnr-comment-count';
        count.id = `comment-count-${paragraphIndex}`;
        count.textContent = '0';

        container.appendChild(svg);
        container.appendChild(count);

        // 点击事件
        container.addEventListener('click', (e) => {
            e.stopPropagation();
            showCommentPanel(paragraphIndex, container);
        });

        return container;
    }

    /**
     * 显示评论面板
     */
    function showCommentPanel(paragraphIndex, triggerElement) {
        // 关闭已打开的面板
        if (activePanel) {
            activePanel.remove();
            activePanel = null;
        }

        // 获取段落位置
        const rect = triggerElement.getBoundingClientRect();
        const comments = paragraphComments[paragraphIndex] || [];

        // 创建面板
        const panel = document.createElement('div');
        panel.className = 'lnr-comment-panel';

        // 计算面板位置
        let left = rect.right + 10;
        let top = rect.top;

        // 边界检测
        if (left + CONFIG.COMMENT_PANEL_WIDTH > window.innerWidth) {
            left = rect.left - CONFIG.COMMENT_PANEL_WIDTH - 10;
        }
        if (top + CONFIG.COMMENT_PANEL_MAX_HEIGHT > window.innerHeight) {
            top = window.innerHeight - CONFIG.COMMENT_PANEL_MAX_HEIGHT - 10;
        }
        if (top < 10) top = 10;

        panel.style.left = `${left}px`;
        panel.style.top = `${top}px`;

        // 面板内容
        panel.innerHTML = `
            <div class="lnr-comment-header">
                <span class="lnr-comment-title">段落评论 (${comments.length})</span>
                <button class="lnr-comment-close" onclick="this.closest('.lnr-comment-panel').remove()">&times;</button>
            </div>
            <ul class="lnr-comment-list" id="comment-list-${paragraphIndex}">
                ${comments.map(comment => `
                    <li class="lnr-comment-item">
                        <div class="lnr-comment-author">${escapeHtml(comment.author || '匿名')}</div>
                        <div class="lnr-comment-text">${escapeHtml(comment.text)}</div>
                        <div class="lnr-comment-time">${formatTime(comment.time)}</div>
                    </li>
                `).join('')}
            </ul>
            <div class="lnr-comment-input-area">
                <textarea class="lnr-comment-input" id="comment-input-${paragraphIndex}" placeholder="写下你的评论..."></textarea>
                <button class="lnr-comment-submit" data-paragraph="${paragraphIndex}">发表评论</button>
            </div>
        `;

        document.body.appendChild(panel);
        activePanel = panel;

        // 绑定提交事件
        const submitBtn = panel.querySelector('.lnr-comment-submit');
        submitBtn.addEventListener('click', () => {
            submitComment(paragraphIndex);
        });

        // 点击外部关闭
        document.addEventListener('click', function closePanel(e) {
            if (!panel.contains(e.target) && !triggerElement.contains(e.target)) {
                panel.remove();
                activePanel = null;
                document.removeEventListener('click', closePanel);
            }
        });
    }

    /**
     * 提交评论
     */
    function submitComment(paragraphIndex) {
        const input = document.getElementById(`comment-input-${paragraphIndex}`);
        const text = input.value.trim();

        if (!text) return;

        const comment = {
            id: Date.now(),
            text: text,
            author: '我',
            time: Date.now()
        };

        // 添加到数据
        if (!paragraphComments[paragraphIndex]) {
            paragraphComments[paragraphIndex] = [];
        }
        paragraphComments[paragraphIndex].push(comment);

        // 更新 UI
        const list = document.getElementById(`comment-list-${paragraphIndex}`);
        const li = document.createElement('li');
        li.className = 'lnr-comment-item';
        li.innerHTML = `
            <div class="lnr-comment-author">${escapeHtml(comment.author)}</div>
            <div class="lnr-comment-text">${escapeHtml(comment.text)}</div>
            <div class="lnr-comment-time">${formatTime(comment.time)}</div>
        `;
        list.appendChild(li);

        // 更新计数
        const countEl = document.getElementById(`comment-count-${paragraphIndex}`);
        if (countEl) {
            countEl.textContent = paragraphComments[paragraphIndex].length;
        }

        // 清空输入
        input.value = '';

        // 保存评论
        saveComments(paragraphIndex);

        // 通知 LNR 应用
        if (window.LNRBridge) {
            window.LNRBridge.onCommentAdded(paragraphIndex, JSON.stringify(comment));
        }
    }

    /**
     * 加载评论
     */
    function loadComments(paragraphIndex) {
        // 尝试从本地存储加载
        try {
            const stored = localStorage.getItem(`lnr_comments_${paragraphIndex}`);
            if (stored) {
                paragraphComments[paragraphIndex] = JSON.parse(stored);
                updateCommentCount(paragraphIndex);
            }
        } catch (e) {
            console.error('加载评论失败:', e);
        }

        // 尝试从 LNR 应用加载
        if (window.LNRBridge && window.LNRBridge.getComments) {
            window.LNRBridge.getComments(paragraphIndex, (comments) => {
                if (comments) {
                    paragraphComments[paragraphIndex] = JSON.parse(comments);
                    updateCommentCount(paragraphIndex);
                }
            });
        }
    }

    /**
     * 保存评论
     */
    function saveComments(paragraphIndex) {
        try {
            const comments = paragraphComments[paragraphIndex] || [];
            localStorage.setItem(`lnr_comments_${paragraphIndex}`, JSON.stringify(comments));
        } catch (e) {
            console.error('保存评论失败:', e);
        }
    }

    /**
     * 更新评论计数
     */
    function updateCommentCount(paragraphIndex) {
        const countEl = document.getElementById(`comment-count-${paragraphIndex}`);
        if (countEl) {
            const count = (paragraphComments[paragraphIndex] || []).length;
            countEl.textContent = count;
            countEl.style.display = count > 0 ? 'block' : 'none';
        }
    }

    /**
     * HTML 转义
     */
    function escapeHtml(text) {
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    }

    /**
     * 格式化时间
     */
    function formatTime(timestamp) {
        const date = new Date(timestamp);
        const now = new Date();
        const diff = now - date;

        if (diff < 60000) return '刚刚';
        if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`;
        if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`;
        if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`;

        return `${date.getMonth() + 1}月${date.getDate()}日`;
    }

    /**
     * 获取所有评论数据（供 LNR 调用）
     */
    window.getAllComments = function() {
        return JSON.stringify(paragraphComments);
    };

    /**
     * 设置评论数据（供 LNR 调用）
     */
    window.setAllComments = function(data) {
        try {
            paragraphComments = JSON.parse(data);
            // 更新所有计数
            Object.keys(paragraphComments).forEach(index => {
                updateCommentCount(parseInt(index));
            });
        } catch (e) {
            console.error('设置评论数据失败:', e);
        }
    };

    // 初始化
    initParagraphComments();

})();

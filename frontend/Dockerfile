# =============================================================
# 校园讲座/活动报名系统 - 前端镜像（Vue3 + Vite + Nginx）
# 构建：docker build -t campus-activity-frontend ./frontend
# =============================================================

# ---------- 阶段 1：构建（npm 安装依赖 + 打包） ----------
FROM node:22-alpine AS builder
WORKDIR /build

# 先复制依赖清单，利用 Docker 层缓存
COPY package.json ./
RUN npm install --registry=https://registry.npmmirror.com

# 复制源码并打包
COPY . .
RUN npm run build

# ---------- 阶段 2：运行（Nginx 托管静态资源 + 反向代理） ----------
FROM nginx:1.27-alpine
WORKDIR /usr/share/nginx/html

# 拷贝构建产物
COPY --from=builder /build/dist ./

# 用自定义 Nginx 配置覆盖默认配置（/api、/upload 反向代理到后端）
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]

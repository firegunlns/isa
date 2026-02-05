# 行业服务助手 - Android Client

基于Kotlin和Jetpack Compose的智能咨询助手Android应用。

## 快速启动

### 使用Android Studio
1. 打开Android Studio
2. 选择"Open an Existing Project"
3. 选择 `android-client` 目录
4. 等待Gradle同步完成
5. 点击Run按钮或按Shift+F10

### 使用命令行
```bash
# 构建Debug APK
./gradlew assembleDebug

# 安装到连接的设备
adb install app/build/outputs/apk/debug/app-debug.apk
```

## 配置

### 服务器地址
在应用设置中配置后端服务器地址（如：http://192.168.1.100:8000/）

### 阿里云语音服务
在设置中配置：
- AccessKey
- AccessKeySecret

**注意：** 目前语音功能使用模拟实现，需要集成真实的阿里云语音SDK才能正常工作。

## 功能特性

- 智能对话
- 语音输入
- 聊天历史
- 行业模板
- 深色/浅色主题

## 技术栈

- Kotlin 1.9.0
- Jetpack Compose
- Room Database
- Retrofit
- Material3 Design

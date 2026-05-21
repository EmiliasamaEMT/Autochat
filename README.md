# autochat

Client-side Fabric mod for Minecraft 26.1.2. It sends a configured chat message or command on a timer.

## Commands

- `/autochat set 60 /heal` - send `/heal` every 60 seconds.
- `/autochat message hello` - set the message text.
- `/autochat interval 60` - set the interval in seconds.
- `/autochat start` - enable automatic sending.
- `/autochat stop` - disable automatic sending.
- `/autochat toggle` - toggle automatic sending.
- `/autochat status` - show the current state.

Messages starting with `/` are sent as commands. Other text is sent as normal chat.

The config is saved to `config/autochat.json`. By default the mod is disabled, with a 60 second interval and `/heal` as the message.

## License

This template is available under the CC0 license. Feel free to learn from it and incorporate it in your own projects.

# 自动聊天

适用于 Minecraft 26.1.2 的客户端 Fabric 模组。它会定时发送已配置的聊天消息或命令。

## 命令

- `/autochat set 60 /heal` - 每 60 秒发送一次 `/heal` 命令。

- `/autochat message hello` - 设置消息文本。

- `/autochat interval 60` - 设置发送间隔（秒）。

- `/autochat start` - 启用自动发送。

- `/autochat stop` - 禁用自动发送。

- `/autochat toggle` - 切换自动发送状态。

- `/autochat status` - 显示当前状态。

以 `/` 开头的消息会作为命令发送。其他文本会作为普通聊天发送。

配置保存在 `config/autochat.json` 文件中。默认情况下，该模组处于禁用状态，发送间隔为 60 秒，消息内容为 `/heal`。

## 许可

本模板采用 CC0 许可协议。欢迎您学习并将其融入到您自己的项目中。
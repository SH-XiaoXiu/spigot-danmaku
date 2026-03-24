# WsMessage

Minecraft 服务器插件，将直播弹幕实时同步到游戏内，并支持观众互动玩法。

## 功能

### 弹幕展示

目前仅支持 [DyCast](https://github.com/skmcj/dycast) 作为消息源，通过 WebSocket 接收其推送的直播间消息，在游戏内以格式化文本广播给所有在线玩家：

- 聊天弹幕
- 礼物消息
- 点赞消息
- 入场消息
- 关注消息

每类消息可独立开关，支持自定义模板、颜色代码和音效。

### 互动玩法

观众可以通过弹幕命令或送礼物触发游戏内效果：

| 玩法 | 触发方式 | 效果 |
|---|---|---|
| `kill` | 弹幕发送 `/kill` | 击杀目标玩家 |
| `boom` | 弹幕发送 `/fuck` | 在目标玩家位置生成爆炸 |
| `heart-attack` | 送出"小心心"礼物 | 对目标玩家造成等于当前生命值的伤害 |

## 前置要求

- Minecraft 1.21.4+（Purpur / Spigot 兼容服务端）
- Java 21
- [DyCast](https://github.com/skmcj/dycast) 作为直播弹幕源

## 构建

```bash
./gradlew build
```

构建产物位于 `build/libs/WsMessage-1.0.0.jar`。

## 安装

1. 将 `build/libs/WsMessage-1.0.0.jar` 复制到服务端 `plugins/` 目录
2. 启动（或重启）服务器
3. 编辑 `plugins/WsMessage/config.yml` 进行配置
4. 将 DyCast 客户端连接至 `ws://<服务器IP>:8765/?token=<你的token>`

## 配置

`config.yml` 主要配置项：

```yaml
target-player: "Yeoc"       # 互动玩法的目标玩家
port: 8765                   # WebSocket 监听端口
token: "change-me-please"    # 客户端连接认证 token

messages:
  chat:
    template: "&a[弹幕] &f{user}&7: &f{content}"
    enable: true
  # ... 其他消息类型

sounds:
  chat: "ENTITY_PLAYER_LEVELUP"
  gift: "ENTITY_PLAYER_BURP"

plays:
  enable: true
```

消息模板支持 `{user}`、`{content}`、`{gift}`、`{count}` 占位符，颜色代码使用 `&` 前缀。

## 指令

所有指令需要 `wsmessage.admin` 权限（默认 OP）：

| 指令 | 说明 |
|---|---|
| `/wsmessage reload` | 重载配置并重启 WebSocket 服务 |
| `/wsmessage status` | 查看服务状态、端口和连接数 |
| `/wsmessage play list` | 列出所有已注册玩法及其状态 |
| `/wsmessage play <名称> <on\|off>` | 启用或禁用指定玩法 |
| `/wsmessage play all <on\|off>` | 批量启用或禁用所有玩法 |

## 项目结构

```
src/main/java/cn/xiuxius/mc/wsmessage/
├── WsMessagePlugin.java          # 插件入口
├── api/                          # 消息分发层
│   ├── MessageSource.java
│   ├── MessageListener.java
│   └── MessageDispatcher.java
├── model/                        # 数据模型
│   ├── CastMessage.java
│   ├── CastUser.java
│   ├── CastGift.java
│   └── ...
├── source/                       # 消息源（WebSocket 服务端）
│   └── DyCastServer.java
└── play/                         # 游戏逻辑层
    ├── danmaku/                  # 弹幕展示
    │   └── DanmakuPrintHandle.java
    └── interplay/                # 互动玩法
        ├── PlayManager.java
        ├── InterplayHandler.java
        └── plays/                # 具体玩法实现
```

## 技术栈

- Java 21
- Gradle 9.3.1 (Kotlin DSL)
- Purpur API 1.21.4
- Java-WebSocket 1.5.7
- Gson 2.11.0

## 消息源

目前仅支持 [DyCast](https://github.com/skmcj/dycast) 作为直播弹幕消息源。插件内置 WebSocket 服务端，接收 DyCast 推送的协议消息。

支持的 DyCast 方法映射：

| DyCast 方法 | 消息类型 |
|---|---|
| `WebcastChatMessage` | CHAT |
| `WebcastGiftMessage` | GIFT |
| `WebcastLikeMessage` | LIKE |
| `WebcastMemberMessage` | MEMBER |
| `WebcastSocialMessage` | SOCIAL |

## 扩展互动玩法

新增玩法只需实现 `Play` 接口并在 `WsMessagePlugin` 中注册，无需修改其他代码。

### 1. 实现 Play 接口

在 `cn.xiuxius.mc.danmaku.play.interplay.plays` 包下创建新类：

```java
package cn.xiuxius.mc.danmaku.play.interplay.plays;

import cn.xiuxius.mc.danmaku.model.CastMessage;
import cn.xiuxius.mc.danmaku.play.interplay.Play;
import cn.xiuxius.mc.danmaku.play.interplay.PlayTrigger;
import cn.xiuxius.mc.danmaku.play.interplay.PlayTriggerType;
import org.bukkit.entity.Player;

public class MyPlay implements Play {

    @Override
    public String getName() {
        return "my-play";  // 唯一名称，用于指令控制
    }

    @Override
    public PlayTrigger getTrigger() {
        // 两种触发方式：
        // COMMAND — 弹幕以 / 开头的指令，value 为指令名（不含 /）
        // GIFT   — 送礼物触发，value 为礼物名称
        return new PlayTrigger(PlayTriggerType.COMMAND, "hello");
    }

    @Override
    public void execute(CastMessage message, Player target) {
        // 在这里编写游戏效果逻辑
        // message 包含弹幕/礼物信息（用户名、内容、礼物等）
        // target 是配置中指定的目标玩家
        target.sendMessage("§a你好！来自弹幕的问候");
    }
}
```

### 2. 注册玩法

在 `WsMessagePlugin.java` 的 `createPlayManager()` 方法中添加注册：

```java
private PlayManager createPlayManager() {
    PlayManager manager = new PlayManager();
    manager.register(new KillPlay());
    manager.register(new BoomPlay());
    manager.register(new HeartAttackPlay());
    manager.register(new MyPlay());  // 添加这一行
    return manager;
}
```

### 3. 完成

重新构建并部署后即可使用：

- **COMMAND 类型**：观众在弹幕中发送 `/hello` 即可触发
- **GIFT 类型**：观众送出指定名称的礼物即可触发（根据礼物数量重复执行）
- 通过 `/wsmessage play my-play on|off` 控制开关

### 注意事项

- `execute()` 在 Bukkit 主线程上执行，可以安全地调用 Bukkit API
- 对于 COMMAND 类型，系统会自动提取 `/` 后的第一个单词作为指令名，忽略后续参数
- 对于 GIFT 类型，如果礼物数量大于 1，会重复调用 `execute()`；建议在方法内检查 `target.isDead()` 避免对已死亡玩家执行无意义操作
- `PlayTrigger` 是 record 类型，可以直接使用 `trigger.type()` 和 `trigger.value()` 访问字段



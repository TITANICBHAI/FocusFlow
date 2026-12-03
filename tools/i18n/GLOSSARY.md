# Translation glossary

Keep the same word for the same thing across the whole app. These match the translated website.

| English | de | es | fr | ja | ko | zh |
|---|---|---|---|---|---|---|
| Focus (session/tab) | Fokus | Enfoque | Focus | 集中 | 집중 | 专注 |
| Schedule (tab) | Zeitplan | Horario | Planning | スケジュール | 일정 | 日程 |
| Defense (tab) | Schutz | Defensa | Défense | 防御 | 방어 | 防御 |
| Stats | Statistiken | Estadísticas | Statistiques | 統計 | 통계 | 统计 |
| Settings | Einstellungen | Ajustes | Réglages | 設定 | 설정 | 设置 |
| block / blocking | blockieren | bloquear / bloqueo | bloquer / blocage | ブロック | 차단 | 屏蔽 |
| permission | Berechtigung | permiso | autorisation | 権限 | 권한 | 权限 |
| Accessibility Service | Bedienungshilfen-Dienst | Servicio de accesibilidad | Service d’accessibilité | ユーザー補助サービス | 접근성 서비스 | 无障碍服务 |
| Usage Access | Nutzungszugriff | Acceso de uso | Accès à l’utilisation | 使用状況へのアクセス | 사용 기록 접근 | 使用情况访问权限 |
| Notifications | Benachrichtigungen | Notificaciones | Notifications | 通知 | 알림 | 通知 |
| Always-On Apps | Immer-aktiv-Apps | Apps siempre activas | Apps toujours actives | 常時ブロックアプリ | 상시 차단 앱 | 常驻屏蔽应用 |
| Defense password | Schutz-Passwort | contraseña de defensa | mot de passe Défense | 防御パスワード | 방어 비밀번호 | 防御密码 |
| app drawer | App-Übersicht | cajón de apps | tiroir d’applications | アプリドロワー | 앱 서랍 | 应用抽屉 |
| Glassiness (launcher) | Glaseffekt | Transparencia | Effet verre | ガラス効果 | 유리 효과 | 玻璃质感 |
| Hidden apps | Ausgeblendete Apps | Apps ocultas | Applications masquées | 非表示のアプリ | 숨긴 앱 | 隐藏的应用 |
| Focus tools | Fokus-Tools | Herramientas de enfoque | Outils de focus | 集中ツール | 집중 도구 | 专注工具 |
| launcher | Launcher | launcher | lanceur | ランチャー | 런처 | 启动器 |
| nudges | Hinweise | Avisos | Rappels | 通知 | 알림 | 提醒 |
| standalone block | Eigenständige Sperre | Bloqueo independiente | Blocage autonome | 単独ブロック | 단독 차단 | 独立屏蔽 |
| matcher (custom rule) | Kriterium | criterio | critère | 条件 | 조건 | 条件 |

The product name FocusFlow is never translated. Use Android placeholders exactly as in English
(%1$s, %1$d) and keep them. Write a literal % as %%. Keep the tone short and plain.

French uses “application(s)”, not “appli(s)”.

Brand-style feature names stay in English everywhere (for example "Nuclear Mode"); words that are only
labels (Focus Mode, Pomodoro Mode, Allowed apps) are translated.

Text that is data, not words: `*date_pattern*` keys are java.time patterns. Translators adapt the order
and quote any literal text in single quotes (for example `M'月'd'日'`); the unit test builds every pattern.

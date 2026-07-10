# Be Nice

Stops hurtful messages (like telling someone to kys) from being sent, and
rewrites them locally if someone sends one to you.

## How it works
- **Outgoing**: `ChatScreenMixin` intercepts `ChatScreen#sendMessage` before your
  message leaves the client. Depending on the configured mode it blocks it, asks
  you to confirm (`BeNiceConfirmScreen`), or auto-censors the flagged words.
- **Incoming**: `ChatComponentMixin` rewrites flagged text before it's drawn in
  your chat box (`ChatComponent#addMessage`) - this only changes what you see
  locally, not what's actually sent over the network or shown to anyone else.
- **Config**: stored at `config/benice.json`. Also adjustable in-game with:
  - `/benice status`
  - `/benice outgoing <on|off>`
  - `/benice incoming <on|off>`
  - `/benice mode <block|confirm|censor>`

## Word list
`MessageFilter.java` has a small starter list of hurtful phrases (things like
"kys", "kill yourself", "end your life", etc.), normalized to catch
spacing/leetspeak tricks.

## Author
Cpvq
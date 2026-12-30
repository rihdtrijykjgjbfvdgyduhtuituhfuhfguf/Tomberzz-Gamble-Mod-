# Tomberzz's Gamble Mod

Client-side Fabric mod for DonutSMP with a themed, animated UI.

- **Profit of the day HUD** - payments received / sent (tax is paid on top), `/sell` and purchases, count-up animation, floating +/- amounts.
- **Win streak** - `=` adds a win, `-` starts a losing streak at -1 (wins and losses stack, a loss always goes to -1). Also `/win` and `/lose`.
- **Payment popup** - follows the menu theme (or classic / neon / minimal / gradient), real skin faces, count-up amount, record tag, timer bar,
  shockwave, lightning, confetti, money rain, fireworks, sounds.
- **Giveaways** - connects to Twitch chat; viewers type `!word IGN` (you choose the word). Live entries, manual add, test viewers,
  and **50 different minigames**, each with its own rules and animation. The winner is drawn fairly from everyone, and the game is built so that player wins.
- **Auctions** - floating item display with top bid and all bids, anti-snipe, item picker with icons.
- **Chat colours / filter, tax HUD, confirm /pay (tax shown on top of the amount).**
- **Menu** (Right Shift) - colour-coded pages, themes (midnight, royal, ocean, sunset, forest, ink), brightness, stars, scrollable page list,
  "Quick actions" with a button for everything. Every HUD can follow the menu theme and can be rainbow. "Move HUDs" drags and resizes them.

## The 50 giveaway games

Battle Chess, Checkers Rampage, Tic-Tac-Toe Final, Connect Four Final, Battleship, Pong Showdown, Pac-Chomp, Duck Hunt, Whack-a-Mole,
Claw Machine, Balloon Pop, Glass Bridge, Red Light Green Light, Musical Chairs, Tug of War, Arm Wrestle, Sumo Smash, Emergency Meeting,
Domino Chain, Meteor Dodge, Slot Machine, Bingo Hall, Lotto Drum, Coin Flip Elimination, Blackjack, Poker Night, Memory Match, Dice Royale,
Archery Range, Hoops Shootout, Penalty Shootout, Bowling Alley, Mini Golf, Diving Contest, Human Cannonball, Fishing Derby, Hangman, Simon Says,
Scratch Card, Snakes & Ladders, Beat the Ender Dragon, Tomberzz's Burp, Redstone Circuit, Nether Portal, Skydive Landing, Door Dash,
Shell Game, Roulette Royale, Rocket Launch, Mining Rush.

Config: `config/tomberzzgamble.json`. Keybinds (Options > Controls): Open menu (Right Shift), Win (=), Lose (-).

## Build

JDK 25, Minecraft 26.2, Fabric Loader >= 0.19.1, Fabric API. Push to GitHub; the workflow builds the jar.

## License

MIT. See `LICENSE`.

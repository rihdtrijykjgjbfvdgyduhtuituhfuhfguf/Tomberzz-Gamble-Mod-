package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** The 50 giveaway minigames. Each one has its own rules and its own animation. */
public final class Games {
    public static final List<GameDef> ALL = new ArrayList<>();
    private static final Map<String, Integer> CAP = new HashMap<>();

    private static void add(String id, String name, String tag, String blurb, int c1, int c2, String item, int cap) {
        ALL.add(new GameDef(id, name, tag, blurb, c1, c2, item, "", ""));
        CAP.put(id, cap);
    }

    private static void add(String id, String name, String tag, String blurb, int c1, int c2, String item, int cap, String a, String b) {
        ALL.add(new GameDef(id, name, tag, blurb, c1, c2, item, a, b));
        CAP.put(id, cap);
    }

    static {
        add("ender_dragon", "Beat the Ender Dragon", "BOSS", "Shoot the end crystals, then swing. The last hit wins!", 0xFF2A1A44, 0xFF0A0614, "dragon_head", 12);
        add("tomberzz_burp", "Tomberzz's Burp", "CONTEST", "Chug a soda and burp into the decibel meter.", 0xFF6A4A2A, 0xFF2A1A0A, "cooked_porkchop", 12);
        add("redstone_circuit", "Redstone Circuit", "PUZZLE", "A signal hunts for the right lamp.", 0xFF3A1A1A, 0xFF120808, "redstone", 10);
        add("nether_portal", "Nether Portal", "BUILD", "Place the obsidian. Light the portal.", 0xFF2A1A44, 0xFF0A0614, "obsidian", 12);
        add("skydive_landing", "Skydive Landing", "SPORT", "Jump out, steer, and land on the bullseye.", 0xFF4A8AE0, 0xFFC8E8FF, "feather", 8);
        add("door_dash", "Door Dash", "PARTY", "Three doors, one real. Pick wrong and bonk.", 0xFF3A3A5A, 0xFF14142A, "oak_door", 10);
        add("shell_game", "Shell Game", "LUCK", "Follow the cup. Who is hiding under it?", 0xFF5A3A2A, 0xFF1E1208, "bowl", 3);
        add("roulette_royale", "Roulette Royale", "LUCK", "Spin the wheel, drop the ball.", 0xFF0A4A2A, 0xFF04180E, "clock", 24);
        add("rocket_launch", "Rocket Launch", "ARCADE", "Blast off! Some explode, one reaches orbit.", 0xFF02020A, 0xFF4A8AE0, "firework_rocket", 10);
        add("mining_rush", "Mining Rush", "ARCADE", "Dig for diamonds. Ore slows you down.", 0xFF4A3A2A, 0xFF14100A, "diamond_pickaxe", 8);

        add("battle_chess", "Battle Chess", "BOARD", "Every player is a piece. Capture until one is left!", 0xFFB58863, 0xFF6B4A2E, "player_head", 12);
        add("checkers_rampage", "Checkers Rampage", "BOARD", "Jump, capture, repeat. Last disc wins.", 0xFF8A3A2A, 0xFF2E1410, "red_concrete", 12);
        add("tic_tac_toe", "Tic-Tac-Toe Final", "BOARD", "Three in a row decides it.", 0xFF2A4A6A, 0xFF0E1E2E, "oak_sign", 10);
        add("connect_four", "Connect Four Final", "BOARD", "Drop the discs, connect four.", 0xFF1F4FA8, 0xFF0A1E4A, "blue_concrete", 10);
        add("battleship", "Battleship", "BOARD", "Call your shots. Sink the fleet first.", 0xFF1E5A8A, 0xFF0A2438, "heart_of_the_sea", 10);
        add("pong_showdown", "Pong Showdown", "ARCADE", "A neon rally. First to five points.", 0xFF101028, 0xFF000010, "slime_ball", 10);
        add("pac_chomp", "Pac-Chomp", "ARCADE", "One hungry chomper, a maze full of ghosts.", 0xFF0A0A3A, 0xFF000010, "golden_apple", 12);
        add("duck_hunt", "Duck Hunt", "ARCADE", "Ducks fly. The hunter shoots. One duck escapes.", 0xFF6AB4E8, 0xFF3A7A2A, "crossbow", 12);
        add("whack_a_mole", "Whack-a-Mole", "ARCADE", "Whack them all. One mole is unwhackable.", 0xFF5A8A3A, 0xFF2A4A1A, "wooden_axe", 10);
        add("claw_machine", "Claw Machine", "ARCADE", "Drop the claw and grab the lucky capsule.", 0xFFD84A8A, 0xFF4A1A3A, "lead", 12);
        add("balloon_pop", "Balloon Pop", "ARCADE", "Darts fly, balloons pop, one floats on.", 0xFF8AD0F0, 0xFFF0A0C8, "firework_star", 12);
        add("glass_bridge", "Glass Bridge", "PARTY", "Pick the strong panel. Pick wrong and fall.", 0xFF3A5A7A, 0xFF08121E, "glass", 8);
        add("red_light", "Red Light, Green Light", "PARTY", "Run on green. Freeze on red. Or else.", 0xFFD8B070, 0xFF6A4A20, "redstone_lamp", 12);
        add("musical_chairs", "Musical Chairs", "PARTY", "When the music stops, grab a chair.", 0xFF7A3A8A, 0xFF2A1233, "note_block", 10);
        add("tug_of_war", "Tug of War", "PARTY", "Two teams, one rope, one mud pit.", 0xFF8A6A3A, 0xFF4A3818, "lead", 12);
        add("arm_wrestle", "Arm Wrestle", "PARTY", "Elbows down. Slam it to the table.", 0xFF6A3A2A, 0xFF2A1410, "iron_ingot", 10);
        add("sumo_smash", "Sumo Smash", "PARTY", "Push them out of the ring!", 0xFFC8A060, 0xFF6A4A20, "hay_block", 8);
        add("emergency_meeting", "Emergency Meeting", "PARTY", "Someone is sus. Vote them out.", 0xFF2A2A44, 0xFF08081A, "ender_eye", 8);
        add("domino_chain", "Domino Chain", "PARTY", "Topple them all. One domino refuses to fall.", 0xFF3A3A4A, 0xFF14141C, "white_concrete", 12);
        add("meteor_dodge", "Meteor Dodge", "PARTY", "Fire from the sky. Keep moving!", 0xFF1A1A3A, 0xFF3A1A1A, "fire_charge", 8);
        add("slot_machine", "Slot Machine", "LUCK", "Pull the lever. Jackpot on the winner.", 0xFF8A1A1A, 0xFF2A0808, "gold_ingot", 12);
        add("bingo_hall", "Bingo Hall", "LUCK", "First card to complete a row shouts BINGO.", 0xFF2A6A4A, 0xFF0E2A1E, "paper", 6);
        add("lotto_drum", "Lotto Drum", "LUCK", "Balls tumble. One shoots out of the chute.", 0xFF4A2A6A, 0xFF1A0E2A, "ender_pearl", 14);
        add("coin_flip", "Coin Flip Elimination", "LUCK", "Heads or tails. Wrong side goes home.", 0xFF6A5A2A, 0xFF2A220E, "gold_nugget", 12);
        add("blackjack", "Blackjack Table", "CARDS", "Hit, stand, and chase twenty-one.", 0xFF1A6A3A, 0xFF08301A, "emerald", 5);
        add("poker_night", "Poker Night", "CARDS", "Five cards each. Best hand takes the pot.", 0xFF1A5A3A, 0xFF0A2A1A, "diamond", 5);
        add("memory_match", "Memory Match", "CARDS", "Flip two cards. Find the pairs.", 0xFF3A2A6A, 0xFF120E2A, "map", 6);
        add("dice_royale", "Dice Royale", "CARDS", "Roll the bones. Highest roll wins.", 0xFF6A1A3A, 0xFF2A0816, "bone", 10);
        add("archery_range", "Archery Range", "SPORT", "Three arrows each. Aim for the gold.", 0xFF6AA84A, 0xFF2A5A1A, "bow", 8);
        add("hoops_shootout", "Hoops Shootout", "SPORT", "Swish! The most baskets wins.", 0xFFC8782A, 0xFF4A280E, "orange_concrete", 8);
        add("penalty_shootout", "Penalty Shootout", "SPORT", "One kick, one keeper, one chance.", 0xFF3A8A3A, 0xFF14401A, "leather", 8);
        add("bowling_alley", "Bowling Alley", "SPORT", "Roll it down the lane. Strike!", 0xFFA8783A, 0xFF3A2410, "bowl", 8);
        add("mini_golf", "Mini Golf", "SPORT", "Fewest strokes wins. Mind the windmill.", 0xFF4AA84A, 0xFF1A5A1A, "iron_shovel", 8);
        add("diving_contest", "Diving Contest", "SPORT", "Tuck, twist, splash. The judges decide.", 0xFF3AA8E8, 0xFF0A4A8A, "water_bucket", 8);
        add("human_cannonball", "Human Cannonball", "SPORT", "Fired from a cannon. Farthest flight wins.", 0xFF7A7A8A, 0xFF2A2A34, "firework_rocket", 8);
        add("fishing_derby", "Fishing Derby", "SPORT", "Cast, wait, reel. The biggest fish wins.", 0xFF3A8AB8, 0xFF0A3A5A, "fishing_rod", 8);
        add("hangman", "Hangman", "WORDS", "Guess the letters. The name appears.", 0xFF5A4A2A, 0xFF1E160A, "oak_sign", 10);
        add("simon_says", "Simon Says", "WORDS", "Repeat the pattern. Slip up and you are out.", 0xFF2A2A5A, 0xFF0A0A1E, "redstone", 8);
        add("scratch_card", "Scratch Card", "LUCK", "Scratch it. Three matching faces win.", 0xFFB8B8C8, 0xFF5A5A6A, "paper", 8);
        add("snakes_ladders", "Snakes & Ladders", "BOARD", "Roll, climb ladders, dodge snakes.", 0xFF5AA83A, 0xFF1E4A1A, "ladder", 4);
    }

    private Games() {}

    public static GameDef byId(String id) {
        for (GameDef d : ALL) if (d.id().equals(id)) return d;
        return ALL.get(0);
    }

    public static int cap(GameDef d) { return CAP.getOrDefault(d.id(), 12); }

    public static String[] ids() { return ALL.stream().map(GameDef::id).toArray(String[]::new); }
    public static String[] names() { return ALL.stream().map(GameDef::name).toArray(String[]::new); }

    /** Builds the animation for one round. names are the players shown; winner is an index into names. */
    public static Minigame create(GameDef d, List<String> n, int w, Random r) {
        return switch (d.id()) {
            case "ender_dragon" -> new EnderDragonGame(d, n, w, r);
            case "tomberzz_burp" -> new BurpGame(d, n, w, r);
            case "redstone_circuit" -> new RedstoneGame(d, n, w, r);
            case "nether_portal" -> new NetherPortalGame(d, n, w, r);
            case "skydive_landing" -> new SkydiveGame(d, n, w, r);
            case "door_dash" -> new DoorDashGame(d, n, w, r);
            case "shell_game" -> new ShellGame(d, n, w, r);
            case "roulette_royale" -> new RouletteGame(d, n, w, r);
            case "rocket_launch" -> new RocketGame(d, n, w, r);
            case "mining_rush" -> new MiningGame(d, n, w, r);
            case "battle_chess" -> new ChessGame(d, n, w, r);
            case "checkers_rampage" -> new CheckersGame(d, n, w, r);
            case "tic_tac_toe" -> new TttGame(d, n, w, r);
            case "connect_four" -> new Connect4Game(d, n, w, r);
            case "battleship" -> new BattleshipGame(d, n, w, r);
            case "pong_showdown" -> new PongGame(d, n, w, r);
            case "pac_chomp" -> new PacmanGame(d, n, w, r);
            case "duck_hunt" -> new DuckHuntGame(d, n, w, r);
            case "whack_a_mole" -> new MoleGame(d, n, w, r);
            case "claw_machine" -> new ClawGame(d, n, w, r);
            case "balloon_pop" -> new BalloonGame(d, n, w, r);
            case "glass_bridge" -> new GlassBridgeGame(d, n, w, r);
            case "red_light" -> new RedLightGame(d, n, w, r);
            case "musical_chairs" -> new ChairsGame(d, n, w, r);
            case "tug_of_war" -> new TugGame(d, n, w, r);
            case "arm_wrestle" -> new ArmWrestleGame(d, n, w, r);
            case "sumo_smash" -> new SumoGame(d, n, w, r);
            case "emergency_meeting" -> new VoteGame(d, n, w, r);
            case "domino_chain" -> new DominoGame(d, n, w, r);
            case "meteor_dodge" -> new MeteorGame(d, n, w, r);
            case "slot_machine" -> new SlotGame(d, n, w, r);
            case "bingo_hall" -> new BingoGame(d, n, w, r);
            case "lotto_drum" -> new LottoGame(d, n, w, r);
            case "coin_flip" -> new CoinGame(d, n, w, r);
            case "blackjack" -> new BlackjackGame(d, n, w, r);
            case "poker_night" -> new PokerGame(d, n, w, r);
            case "memory_match" -> new MemoryGame(d, n, w, r);
            case "dice_royale" -> new DiceGame(d, n, w, r);
            case "archery_range" -> new ArcheryGame(d, n, w, r);
            case "hoops_shootout" -> new HoopsGame(d, n, w, r);
            case "penalty_shootout" -> new PenaltyGame(d, n, w, r);
            case "bowling_alley" -> new BowlingGame(d, n, w, r);
            case "mini_golf" -> new GolfGame(d, n, w, r);
            case "diving_contest" -> new DivingGame(d, n, w, r);
            case "human_cannonball" -> new CannonGame(d, n, w, r);
            case "fishing_derby" -> new FishingGame(d, n, w, r);
            case "hangman" -> new HangmanGame(d, n, w, r);
            case "simon_says" -> new SimonGame(d, n, w, r);
            case "scratch_card" -> new ScratchGame(d, n, w, r);
            case "snakes_ladders" -> new SnakesGame(d, n, w, r);
            default -> new EnderDragonGame(d, n, w, r);
        };
    }
}

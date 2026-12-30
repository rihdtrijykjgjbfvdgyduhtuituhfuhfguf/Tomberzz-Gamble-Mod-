package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

/** Plays configurable UI sounds, with repeats and an optional second sound. */
public final class Sounds {
    public static final String[] IDS = {"entity.player.levelup", "block.note_block.pling", "block.note_block.bell",
            "block.note_block.chime", "entity.experience_orb.pickup", "ui.toast.challenge_complete", "item.totem.use",
            "entity.firework_rocket.blast", "block.anvil.land", "entity.villager.yes", "block.amethyst_block.chime", "none"};
    public static final String[] NAMES = {"Level up", "Pling", "Bell", "Chime", "XP orb", "Challenge complete",
            "Totem", "Firework", "Anvil", "Villager yes", "Amethyst", "None"};

    private record Pending(long at, String id, float vol, float pitch) {}
    private static final List<Pending> queue = new ArrayList<>();

    private Sounds() {}

    public static void play(String id, float vol, float pitch) {
        if (id == null || id.equals("none")) return;
        try {
            Minecraft mc = Minecraft.getInstance();
            SoundEvent ev = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("minecraft", id));
            mc.getSoundManager().play(SimpleSoundInstance.forUI(ev, pitch, vol));
        } catch (Exception ignored) { }
    }

    public static void popup(boolean queued) {
        Cfg c = Cfg.I;
        if (!c.soundEnabled || (queued && !c.soundForQueued)) return;
        long now = System.currentTimeMillis();
        int reps = Math.max(1, Math.round(c.soundRepeat));
        for (int i = 0; i < reps; i++) {
            queue.add(new Pending(now + i * 260L, c.soundId, c.soundVolume, c.soundPitch));
            if (!c.soundId2.equals("none"))
                queue.add(new Pending(now + i * 260L + (long) c.sound2DelayMs, c.soundId2, c.soundVolume, c.soundPitch));
        }
    }

    public static void confirm() {
        Cfg c = Cfg.I;
        if (c.confirmSoundEnabled) play(c.confirmSoundId, c.soundVolume, 1f);
    }

    public static void tick() {
        if (queue.isEmpty()) return;
        long now = System.currentTimeMillis();
        for (int i = queue.size() - 1; i >= 0; i--) {
            Pending p = queue.get(i);
            if (p.at <= now) { queue.remove(i); play(p.id, p.vol, p.pitch); }
        }
    }
}

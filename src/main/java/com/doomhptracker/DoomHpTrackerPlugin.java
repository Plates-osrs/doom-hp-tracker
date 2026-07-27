package com.doomhptracker;

import com.google.gson.Gson;
import com.google.inject.Provides;
import com.xpdrops.predictedhit.PredictedHit;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.events.*;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.PluginMessage;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

import javax.inject.Inject;
import java.util.Map;

@Slf4j
@PluginDescriptor(
        name = "Doom HP Tracker",
        description = "Predicts when your hit will kill Doom of Mokhaiotl and highlights its tile",
        tags = {"doom", "mokhaiotl", "hp", "highlight", "pvm"}
)
public class DoomHpTrackerPlugin extends Plugin
{
    static final int DOOM_NORMAL_ID = 14707;
    static final int DOOM_SHIELD_ID = 14708;
    static final int DOOM_CAR_ID    = 14709;

    private static final int DOOM_REGION_ID = 5268;

    static final int[] DELVE_MAX_HP = {
        525,  // delve 1
        550,  // delve 2
        575,  // delve 3
        600,  // delve 4
        625,  // delve 5
        650,  // delve 6
        650,  // delve 7
        675,  // delve 8
        625   // delve 9+ (deep delve)
    };

    @Inject private Client client;
    @Inject private DoomHpTrackerConfig config;
    @Inject private OverlayManager overlayManager;
    @Inject private DoomHpTrackerOverlay overlay;
    @Inject private Gson gson;

    NPC doomNpc = null;
    private int trackedHp = -1;
    private int maxHp = 525;
    private int lastPredictedDamage = 0;
    boolean killHighlightActive = false;
    private int currentDoomId = -1;
    private int debugTickCounter = 0;
    private int completedFights = 0;
    private boolean inDoomRegion = false;

    @Override
    protected void startUp()
    {
        overlayManager.add(overlay);
        completedFights = 0;
        inDoomRegion = false;
        log.warn("DoomHpTracker: Plugin started");
    }

    @Override
    protected void shutDown()
    {
        overlayManager.remove(overlay);
        resetFight();
        log.warn("DoomHpTracker: Plugin stopped");
    }

    private void resetFight()
    {
        doomNpc = null;
        trackedHp = -1;
        maxHp = 525;
        lastPredictedDamage = 0;
        killHighlightActive = false;
        currentDoomId = -1;
        debugTickCounter = 0;
    }

    private int currentDelveMaxHp()
    {
        int index = Math.min(completedFights, DELVE_MAX_HP.length - 1);
        return DELVE_MAX_HP[index];
    }

    // -------------------------------------------------------------------------
    // Region tracking
    // -------------------------------------------------------------------------

    @Subscribe
    public void onGameTick(GameTick event)
    {
        if (client.getLocalPlayer() != null)
        {
            int[] regions = client.getMapRegions();
            boolean nowInRegion = false;
            if (regions != null)
            {
                for (int region : regions)
                {
                    if (region == DOOM_REGION_ID)
                    {
                        nowInRegion = true;
                        break;
                    }
                }
            }

            if (!nowInRegion && inDoomRegion)
            {
                log.warn("DoomHpTracker: Left Doom arena. Resetting completedFights to 0.");
                completedFights = 0;
                resetFight();
            }

            inDoomRegion = nowInRegion;
        }

        if (doomNpc == null || trackedHp == -1)
        {
            return;
        }

        debugTickCounter++;
        if (debugTickCounter >= 10)
        {
            debugTickCounter = 0;
            log.warn("DoomHpTracker: [periodic] trackedHp={} maxHp={} lastPredictedDamage={} highlight={} delve={}",
                    trackedHp, maxHp, lastPredictedDamage, killHighlightActive, completedFights + 1);
        }
    }

    // -------------------------------------------------------------------------
    // NPC lifecycle
    // -------------------------------------------------------------------------

    @Subscribe
    public void onNpcSpawned(NpcSpawned event)
    {
        NPC npc = event.getNpc();
        int id = npc.getId();

        if (id != DOOM_NORMAL_ID && id != DOOM_SHIELD_ID && id != DOOM_CAR_ID)
        {
            return;
        }

        log.warn("DoomHpTracker: NPC spawned id={}", id);

        if (doomNpc == null || trackedHp <= 0)
        {
            // Either first spawn or trackedHp=0 meaning previous fight ended
            // without a clean despawn event — treat as a fresh fight
            if (trackedHp <= 0 && doomNpc != null)
            {
                log.warn("DoomHpTracker: Detected missed despawn (trackedHp={}), incrementing completedFights and starting fresh", trackedHp);
                completedFights++;
            }
            doomNpc = npc;
            currentDoomId = id;
            maxHp = currentDelveMaxHp();
            trackedHp = maxHp;
            lastPredictedDamage = 0;
            killHighlightActive = false;

            log.warn("DoomHpTracker: Fight started. delve={} maxHp={}",
                    completedFights + 1, maxHp);
        }
        else
        {
            doomNpc = npc;
            currentDoomId = id;
            log.warn("DoomHpTracker: Phase transition to id={}. trackedHp={}", id, trackedHp);
        }
    }

    @Subscribe
    public void onNpcDespawned(NpcDespawned event)
    {
        NPC npc = event.getNpc();
        int id = npc.getId();

        if (id != DOOM_NORMAL_ID && id != DOOM_SHIELD_ID && id != DOOM_CAR_ID)
        {
            return;
        }

        if (npc.getHealthRatio() == 0)
        {
            completedFights++;
            log.warn("DoomHpTracker: Doom died. completedFights={} next delve={} next maxHp={}",
                    completedFights, completedFights + 1, currentDelveMaxHp());
            resetFight();
        }
    }

    // -------------------------------------------------------------------------
    // Hitsplat — always used for HP tracking
    // -------------------------------------------------------------------------

    @Subscribe
    public void onHitsplatApplied(HitsplatApplied event)
    {
        if (doomNpc == null || !(event.getActor() instanceof NPC))
        {
            return;
        }

        NPC npc = (NPC) event.getActor();
        int id = npc.getId();

        if (id != DOOM_NORMAL_ID && id != DOOM_CAR_ID)
        {
            if (id == DOOM_SHIELD_ID)
            {
                log.warn("DoomHpTracker: Hitsplat on shield ignored damage={}", event.getHitsplat().getAmount());
            }
            return;
        }

        int damage = event.getHitsplat().getAmount();
        int prevHp = trackedHp;
        trackedHp = Math.max(0, trackedHp - damage);

        if (damage > 0)
        {
            lastPredictedDamage = 0;
            killHighlightActive = trackedHp <= 0;
        }

        log.warn("DoomHpTracker: Hitsplat damage={} trackedHp={}->{} mode={} highlight={}",
                damage, prevHp, trackedHp,
                trackedHp > config.maxHit() ? "hitsplat-only" : "xp-prediction",
                killHighlightActive);
    }

    // -------------------------------------------------------------------------
    // Predicted hit from Customizable XP Drops plugin
    // Fires per hit with the exact predicted damage — no XP conversion needed,
    // no batching, no NPC XP modifier math. Clean per-hit prediction.
    // Requires: Use Customizable XP drops OFF, Show predicted hit ON in the
    // Customizable XP Drops plugin settings.
    // -------------------------------------------------------------------------

    @Subscribe
    public void onPluginMessage(PluginMessage event)
    {
        if (!"customizable-xp-drops".equals(event.getNamespace())
                || !"predicted-hit".equals(event.getName()))
        {
            return;
        }

        if (doomNpc == null)
        {
            return;
        }

        // Only predict during normal or car phase
        if (currentDoomId != DOOM_NORMAL_ID && currentDoomId != DOOM_CAR_ID)
        {
            log.warn("DoomHpTracker: Predicted hit ignored — shield phase");
            return;
        }

        // Only predict below maxHit threshold
        if (trackedHp > config.maxHit())
        {
            log.warn("DoomHpTracker: Predicted hit ignored — trackedHp={} above maxHit={}",
                    trackedHp, config.maxHit());
            return;
        }

        try
        {
            Map<String, Object> data = event.getData();
            Object json = data.get("value");
            PredictedHit predictedHit = gson.fromJson(json.toString(), PredictedHit.class);

            // Verify this hit is targeting Doom specifically
            if (predictedHit.getNpcId() != DOOM_NORMAL_ID
                    && predictedHit.getNpcId() != DOOM_CAR_ID)
            {
                log.warn("DoomHpTracker: Predicted hit ignored — targeting npcId={} not Doom",
                        predictedHit.getNpcId());
                return;
            }

            int predictedDamage = predictedHit.getHit();

            if (predictedDamage < 0)
            {
                log.warn("DoomHpTracker: Predicted hit invalid hit={}", predictedDamage);
                return;
            }

            lastPredictedDamage = predictedDamage;

            int predictedRemainingHp = trackedHp - predictedDamage;
            boolean wasActive = killHighlightActive;
            killHighlightActive = predictedRemainingHp <= 0;

            log.warn("DoomHpTracker: Predicted hit={} trackedHp={} predictedRemainingHp={} npcId={} highlight={}",
                    predictedDamage, trackedHp, predictedRemainingHp,
                    predictedHit.getNpcId(), killHighlightActive);

            if (!wasActive && killHighlightActive)
            {
                log.warn("DoomHpTracker: *** KILL HIGHLIGHT ACTIVATED ***");
            }
        }
        catch (Exception e)
        {
            log.warn("DoomHpTracker: Failed to parse predicted hit message: {}", e.getMessage());
        }
    }

    @Provides
    DoomHpTrackerConfig provideConfig(ConfigManager configManager)
    {
        return configManager.getConfig(DoomHpTrackerConfig.class);
    }
}

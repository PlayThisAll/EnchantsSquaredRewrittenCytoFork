package me.athlaeos.enchantssquared.statuses.on_attacked;

import me.athlaeos.enchantssquared.config.ConfigManager;
import me.athlaeos.enchantssquared.managers.CustomStatusManager;
import me.athlaeos.enchantssquared.statuses.CustomStatus;
import me.athlaeos.enchantssquared.statuses.StatusData;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.entity.LivingEntity;
import org.bukkit.Particle;
import org.bukkit.util.Vector;

public class voidStruckStatus extends CustomStatus implements TriggerOnAttackedStatus {
    private final YamlConfiguration config;
    private final double damageBase;
    private final double damageLevel;
    private final double rangedPenalty;
    private final double timeScale;

    public voidStruckStatus(int id, String type) {
        super(id, type);
        this.config = ConfigManager.getInstance().getConfig("config.yml").get();
        //todo: intialize and configure this status effect
        this.damageBase = config.getDouble("status_effect_configuration.void_touched.damage_base");
        this.damageLevel = config.getDouble("status_effect_configuration.void_touched.damage_lv");
        this.rangedPenalty = config.getDouble("status_effect_configuration.void_touched.ranged_damage_penalty");
        this.timeScale = config.getDouble("status_effect_configuration.void_touched.time_scale");

        setParticle(
            Particle.FALLING_OBSIDIAN_TEAR,
            (Double) 1.25,
            new Vector(1, 1, 1),
            16,
            true
        );
    }

    public void onAttacked(EntityDamageByEntityEvent e, LivingEntity realAttacker) {
        LivingEntity victim = (LivingEntity) e.getEntity();
        StatusData data = getStatusData(victim.getUniqueId());
        if(data == null) return;
        if(data.getEndTime() < CustomStatusManager.getInstance().getTickCount()) {
            removeStatus(data);
            return;
        }
        double baseDamageMulti = damageBase + ((data.getEnchantLevel() - 1) * damageLevel) - 1;
        double scaledDamageMulti = (baseDamageMulti * (1 - timeScale)) + (baseDamageMulti * timeScale * data.getPassedDurationPercent()) * (1 - rangedPenalty);
        e.setDamage(e.getDamage() * (scaledDamageMulti + 1));
        removeStatus(data);
    }
}
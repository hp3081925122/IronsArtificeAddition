package com.hp.irons_artifice_addition.guide.data;

import io.redspace.irons_artifice.data.FireMode;
import io.redspace.irons_artifice.data.ShotComponents;
import io.redspace.irons_artifice.gun.GunProfile;
import io.redspace.irons_artifice.gun.ShotProfile;
import io.redspace.irons_artifice.item.GunItem;
import io.redspace.irons_artifice.item.GunplayManager;
import io.redspace.irons_artifice.registry.IronsArtificeItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

// 动态扫描注册表构建枪械基础性能速查缓存，自动兼容原模组与第三方附属新增的枪械。
public final class ArtificeGuideCache {
    private static final DecimalFormat NUMBER_FORMAT = new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ROOT));

    private static volatile Snapshot cached;

    private ArtificeGuideCache() {
    }

    public static Snapshot getOrBuild() {
        Snapshot current = cached;
        if (current == null) {
            current = buildSnapshot();
            cached = current;
        }
        return current;
    }

    public static Snapshot rebuild() {
        Snapshot rebuilt = buildSnapshot();
        cached = rebuilt;
        return rebuilt;
    }

    public static void invalidate() {
        cached = null;
    }

    public static List<FirearmGuideRecipe> getFirearmRecipes() {
        return getOrBuild().firearms();
    }

    public static ItemStack getFirearmCategoryIcon() {
        return IronsArtificeItems.CLOCKWORK_RIFLE.get().getDefaultInstance();
    }

    public static List<ItemStack> getAllCatalystGuns() {
        List<ItemStack> guns = new ArrayList<>();
        for (FirearmGuideRecipe firearm : getOrBuild().firearms()) {
            guns.add(firearm.gunStack());
        }
        if (guns.isEmpty()) {
            guns.add(IronsArtificeItems.FLINTLOCK_PISTOL.get().getDefaultInstance());
        }
        return List.copyOf(guns);
    }

    private static Snapshot buildSnapshot() {
        List<FirearmGuideRecipe> firearms = new ArrayList<>();

        List<ResourceLocation> itemIds = new ArrayList<>(BuiltInRegistries.ITEM.keySet());
        itemIds.sort(Comparator.comparing(ResourceLocation::toString));

        for (ResourceLocation id : itemIds) {
            Item item = BuiltInRegistries.ITEM.get(id);
            if (item instanceof GunItem gunItem) {
                firearms.add(buildFirearmRecipe(id, gunItem));
            }
        }

        return new Snapshot(List.copyOf(firearms));
    }

    private static FirearmGuideRecipe buildFirearmRecipe(ResourceLocation id, GunItem gunItem) {
        ItemStack stack = new ItemStack(gunItem);
        GunProfile profile = gunItem.getGun();
        ShotProfile shot = GunplayManager.compose(null, profile, stack);

        double damage = shot.value(ShotComponents.DAMAGE);
        int projectiles = Math.max(1, (int) Math.round(shot.value(ShotComponents.PROJECTILE_COUNT)));
        int speedPercent = (int) Math.round(100.0D * shot.value(ShotComponents.BULLET_SPEED) / 12.0D);
        int fireDelayTicks = Math.max(1, shot.fireDelayTicks());
        double fireRate = 20.0D / fireDelayTicks;
        double reloadMultiplier = Math.max(0.05D, shot.value(ShotComponents.RELOAD_SPEED_MULTIPLIER));
        double reloadSeconds = (profile.reloadTimeTicks() / 20.0D) / reloadMultiplier;
        double spread = shot.value(ShotComponents.SPREAD);

        List<Component> stats = new ArrayList<>();
        if (projectiles > 1) {
            stats.add(Component.translatable(
                    "jei.irons_artifice_addition.firearm.stat.damage_pellets",
                    NUMBER_FORMAT.format(damage),
                    projectiles,
                    NUMBER_FORMAT.format(damage * projectiles)
            ));
        } else {
            stats.add(Component.translatable("jei.irons_artifice_addition.firearm.stat.damage", NUMBER_FORMAT.format(damage)));
        }
        stats.add(Component.translatable("jei.irons_artifice_addition.firearm.stat.magazine", profile.magazineCapacity()));
        if (profile.magazineCapacity() > 1) {
            stats.add(Component.translatable("jei.irons_artifice_addition.firearm.stat.fire_rate", NUMBER_FORMAT.format(fireRate)));
        }
        stats.add(Component.translatable("jei.irons_artifice_addition.firearm.stat.reload", NUMBER_FORMAT.format(reloadSeconds)));
        stats.add(Component.translatable("jei.irons_artifice_addition.firearm.stat.speed", speedPercent));
        stats.add(Component.translatable("jei.irons_artifice_addition.firearm.stat.spread", NUMBER_FORMAT.format(spread)));
        stats.add(Component.translatable("jei.irons_artifice_addition.firearm.stat.slots", profile.modifierSlots()));

        Component fireModeName = shot.fireMode() == FireMode.AUTO
                ? Component.translatable("jei.irons_artifice_addition.firearm.mode.auto")
                : Component.translatable("jei.irons_artifice_addition.firearm.mode.semi");

        return new FirearmGuideRecipe(
                id,
                stack,
                stack.getHoverName(),
                fireModeName,
                profile.modifierSlots(),
                profile.magazineCapacity(),
                List.copyOf(stats)
        );
    }

    public record Snapshot(List<FirearmGuideRecipe> firearms) {
    }
}

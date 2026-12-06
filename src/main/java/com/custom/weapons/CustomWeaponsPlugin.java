package com.custom.weapons;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CustomWeaponsPlugin extends JavaPlugin implements Listener {

    private NamespacedKey weaponKey;
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    @Override
    public void onEnable() {
        weaponKey = new NamespacedKey(this, "custom_weapon_type");
        getServer().getPluginManager().registerEvents(this, this);
        registerRecipes();
        startPassiveTask();
    }

    private ItemStack getFireSpear() {
        return createWeapon(Material.TRIDENT, "fire_spear", "Fire Spear", NamedTextColor.RED,
                List.of("Ability 1: Right-Click for Lunge 5", "Ability 2: Permanent Speed II"));
    }

    private ItemStack getReachSword() {
        ItemStack reachSword = createWeapon(Material.NETHERITE_SWORD, "reach_sword", "Reach Blade", NamedTextColor.DARK_PURPLE,
                List.of("Ability 1: +4 Block Reach", "Ability 2: Permanent Strength II"));
        ItemMeta swordMeta = reachSword.getItemMeta();
        AttributeModifier reachMod = new AttributeModifier(
                new NamespacedKey(this, "sword_reach"),
                4.0,
                AttributeModifier.Operation.ADD_NUMBER,
                EquipmentSlotGroup.MAINHAND
        );
        swordMeta.addAttributeModifier(Attribute.ENTITY_INTERACTION_RANGE, reachMod);
        reachSword.setItemMeta(swordMeta);
        return reachSword;
    }

    private ItemStack getHeavyMace() {
        return createWeapon(Material.MACE, "heavy_mace", "Titan Mace", NamedTextColor.GOLD,
                List.of("Ability 1: Auto Shield Breaking", "Ability 2: Sneak + Q (Drop) for High Jump"));
    }

    private void registerRecipes() {
        ShapedRecipe spearRecipe = new ShapedRecipe(new NamespacedKey(this, "fire_spear_recipe"), getFireSpear());
        spearRecipe.shape("DRF", "RBR", "BRD");
        spearRecipe.setIngredient('D', Material.DIAMOND_BLOCK);
        spearRecipe.setIngredient('R', Material.REDSTONE_BLOCK);
        spearRecipe.setIngredient('F', Material.FIRE_CHARGE);
        spearRecipe.setIngredient('B', Material.BREEZE_ROD);
        Bukkit.addRecipe(spearRecipe);

        ShapedRecipe swordRecipe = new ShapedRecipe(new NamespacedKey(this, "reach_sword_recipe"), getReachSword());
        swordRecipe.shape(" N ", "INI", "DBD");
        swordRecipe.setIngredient('N', Material.NETHERITE_INGOT);
        swordRecipe.setIngredient('I', Material.IRON_BLOCK);
        swordRecipe.setIngredient('D', Material.DIAMOND_BLOCK);
        swordRecipe.setIngredient('B', Material.BREEZE_ROD);
        Bukkit.addRecipe(swordRecipe);

        ShapedRecipe maceRecipe = new ShapedRecipe(new NamespacedKey(this, "heavy_mace_recipe"), getHeavyMace());
        maceRecipe.shape("AHA", "NSN", " B ");
        maceRecipe.setIngredient('A', Material.AMETHYST_SHARD);
        maceRecipe.setIngredient('H', Material.HEAVY_CORE);
        maceRecipe.setIngredient('N', Material.NETHERITE_INGOT);
        maceRecipe.setIngredient('S', Material.SKELETON_SKULL);
        maceRecipe.setIngredient('B', Material.BREEZE_ROD);
        Bukkit.addRecipe(maceRecipe);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("getweapon")) return false;
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Only players can run this command.", NamedTextColor.RED));
            return true;
        }
        if (args.length == 0) {
            player.sendMessage(Component.text("Usage: /getweapon <spear|sword|mace|all>", NamedTextColor.YELLOW));
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "spear" -> {
                player.getInventory().addItem(getFireSpear());
                player.sendMessage(Component.text("Gave you the Fire Spear!", NamedTextColor.GREEN));
            }
            case "sword" -> {
                player.getInventory().addItem(getReachSword());
                player.sendMessage(Component.text("Gave you the Reach Blade!", NamedTextColor.GREEN));
            }
            case "mace" -> {
                player.getInventory().addItem(getHeavyMace());
                player.sendMessage(Component.text("Gave you the Titan Mace!", NamedTextColor.GREEN));
            }
            case "all" -> {
                player.getInventory().addItem(getFireSpear(), getReachSword(), getHeavyMace());
                player.sendMessage(Component.text("Gave you all 3 Mythic Weapons!", NamedTextColor.GREEN));
            }
            default -> player.sendMessage(Component.text("Unknown weapon! Use: spear, sword, mace, or all.", NamedTextColor.RED));
        }
        return true;
    }

    private ItemStack createWeapon(Material mat, String id, String name, NamedTextColor color, List<String> loreLines) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(name, color).decoration(TextDecoration.BOLD, true));
        meta.lore(loreLines.stream().map(line -> (Component) Component.text(line, NamedTextColor.GRAY)).toList());
        meta.getPersistentDataContainer().set(weaponKey, PersistentDataType.STRING, id);
        item.setItemMeta(meta);
        return item;
    }

    private String getWeaponId(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(weaponKey, PersistentDataType.STRING);
    }

    private void startPassiveTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    ItemStack mainHand = player.getInventory().getItemInMainHand();
                    String id = getWeaponId(mainHand);
                    if ("fire_spear".equals(id)) {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 1, true, false));
                    } else if ("reach_sword".equals(id)) {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 40, 1, true, false));
                    }
                }
            }
        }.runTaskTimer(this, 0L, 20L);
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Player player = event.getPlayer();
        String id = getWeaponId(player.getInventory().getItemInMainHand());
        if ("fire_spear".equals(id)) {
            event.setCancelled(true);
            if (checkCooldown(player, 3)) {
                Vector dir = player.getLocation().getDirection().normalize().multiply(2.8);
                dir.setY(Math.max(dir.getY(), 0.4));
                player.setVelocity(dir);
                player.getWorld().playSound(player.getLocation(), Sound.ITEM_TRIDENT_RIPTIDE_3, 1f, 1f);
            }
        }
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItemDrop().getItemStack();
        if ("heavy_mace".equals(getWeaponId(item)) && player.isSneaking()) {
            event.setCancelled(true);
            if (checkCooldown(player, 5)) {
                player.setVelocity(new Vector(0, 1.8, 0));
                player.getWorld().playSound(player.getLocation(), Sound.ENTITY_BREEZE_JUMP, 1f, 1f);
            }
        }
    }

    @EventHandler
    public void onHit(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player attacker) || !(event.getEntity() instanceof Player victim)) return;
        String id = getWeaponId(attacker.getInventory().getItemInMainHand());
        if ("heavy_mace".equals(id) && victim.isBlocking()) {
            victim.setCooldown(Material.SHIELD, 100);
            victim.clearActiveItem();
            victim.getWorld().playSound(victim.getLocation(), Sound.ITEM_SHIELD_BREAK, 1f, 1f);
        }
    }

    @EventHandler
    public void onCraft(CraftItemEvent event) {
        if (!(event.getWhoClicked() instanceof Player crafter)) return;
        ItemStack result = event.getCurrentItem();
        String id = getWeaponId(result);
        if (id == null) return;
        String weaponName = switch (id) {
            case "fire_spear" -> "Fire Spear";
            case "reach_sword" -> "Reach Blade";
            case "heavy_mace" -> "Titan Mace";
            default -> "Mythic Weapon";
        };
        Location loc = crafter.getLocation();
        String coords = String.format("X: %d, Y: %d, Z: %d (%s)", loc.getBlockX(), loc.getBlockY(), loc.getBlockZ(), loc.getWorld().getName());
        Title warningTitle = Title.title(
                Component.text("⚠ MYTHIC WEAPON CRAFTED ⚠", NamedTextColor.RED, TextDecoration.BOLD),
                Component.text(crafter.getName() + " crafted the " + weaponName + "!", NamedTextColor.GOLD),
                Title.Times.times(Duration.ofMillis(500), Duration.ofSeconds(4), Duration.ofSeconds(1))
        );
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.showTitle(warningTitle);
            p.playSound(p.getLocation(), Sound.ENTITY_WITHER_SPAWN, 0.8f, 1f);
            p.sendMessage(Component.text("----------------------------------------", NamedTextColor.DARK_RED));
            p.sendMessage(Component.text(crafter.getName() + " crafted the " + weaponName + "!", NamedTextColor.GOLD));
            p.sendMessage(Component.text("Location: " + coords, NamedTextColor.YELLOW));
            p.sendMessage(Component.text("Guard it for 10 MINUTES! Location broadcasts every 2 mins.", NamedTextColor.RED));
            p.sendMessage(Component.text("----------------------------------------", NamedTextColor.DARK_RED));
        }
        startGuardTimer(crafter.getUniqueId(), id, weaponName);
    }

    private void startGuardTimer(UUID initialHolder, String weaponId, String weaponName) {
        new BukkitRunnable() {
            int minutesPassed = 0;
            @Override
            public void run() {
                minutesPassed += 2;
                Player currentHolder = findHolder(weaponId);
                if (minutesPassed >= 10) {
                    String winner = (currentHolder != null) ? currentHolder.getName() : "No one";
                    Bukkit.broadcast(Component.text("✔ The 10-minute guard period for the " + weaponName + " has ended! Secured by: " + winner, NamedTextColor.GREEN));
                    cancel();
                    return;
                }
                if (currentHolder != null) {
                    Location l = currentHolder.getLocation();
                    Bukkit.broadcast(Component.text("⚠ [" + (10 - minutesPassed) + "m left] " + weaponName + " is held by " +
                            currentHolder.getName() + " at X:" + l.getBlockX() + " Y:" + l.getBlockY() + " Z:" + l.getBlockZ(), NamedTextColor.RED));
                } else {
                    Bukkit.broadcast(Component.text("⚠ [" + (10 - minutesPassed) + "m left] The " + weaponName + " is currently dropped or stored!", NamedTextColor.YELLOW));
                }
            }
        }.runTaskTimer(this, 2400L, 2400L);
    }

    private Player findHolder(String weaponId) {
        for (Player p : Bukkit.getOnlinePlayers()) {
            for (ItemStack item : p.getInventory().getContents()) {
                if (weaponId.equals(getWeaponId(item))) return p;
            }
        }
        return null;
    }

    @EventHandler
    public void onHolderDeath(PlayerDeathEvent event) {
        for (ItemStack drop : event.getDrops()) {
            String id = getWeaponId(drop);
            if (id != null) {
                Location l = event.getEntity().getLocation();
                Bukkit.broadcast(Component.text("☠ A Mythic Weapon was dropped at X:" + l.getBlockX() + " Y:" + l.getBlockY() + " Z:" + l.getBlockZ() + "!", NamedTextColor.DARK_RED));
            }
        }
    }

    private boolean checkCooldown(Player player, int seconds) {
        long now = System.currentTimeMillis();
        long lastUsed = cooldowns.getOrDefault(player.getUniqueId(), 0L);
        if ((now - lastUsed) < seconds * 1000L) {
            long left = seconds - ((now - lastUsed) / 1000L);
            player.sendActionBar(Component.text("Ability on cooldown: " + left + "s", NamedTextColor.RED));
            return false;
        }
        cooldowns.put(player.getUniqueId(), now);
        return true;
    }
}

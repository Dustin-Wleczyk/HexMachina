package com.hakimen.hex_machina.common.entity;

import at.petrak.hexcasting.api.casting.ParticleSpray;
import at.petrak.hexcasting.common.lib.hex.HexActions;
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM;
import at.petrak.hexcasting.api.casting.iota.*;
import at.petrak.hexcasting.common.lib.hex.HexEvalSounds;
import at.petrak.hexcasting.common.msgs.MsgNewSpiralPatternsS2C;
import at.petrak.hexcasting.api.HexAPI;
import com.hakimen.hex_machina.common.hex.envs.BulletProjectileEnv;
import com.hakimen.hex_machina.common.items.LegacyGunData;
import com.hakimen.hex_machina.common.registry.EntityRegister;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BulletProjectile extends ThrowableProjectile {

    public static final String BULLET_DATA = "Bullet";
    public static final String BLOCK_CAST = "BlockCast";
    public static final String PLAYER = "Player";
    public static final String GUN = "Gun";
    private static final String SHOT_HAND = "ShotHand";


    List<Iota> iotasToCast;
    ItemStack gun = ItemStack.EMPTY;
    UUID player;
    boolean isBlockCast;
    private InteractionHand shotHand;
    private List<CompoundTag> unreadableProgram;
    private CompoundTag unreadableGun;

    public BulletProjectile(Level level) {
        super(EntityRegister.BULLET_PROJECTILE.get(), level);
        iotasToCast = new ArrayList<>();
        isBlockCast = false;
    }

    public BulletProjectile(Level level, List<Iota> iotasToCast, boolean isBlockCast, ItemStack gun, UUID player) {
        super(EntityRegister.BULLET_PROJECTILE.get(), level);
        this.iotasToCast = iotasToCast;
        this.isBlockCast = isBlockCast;
        this.gun = gun;
        this.player = player;
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {

    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput input) {
        super.readAdditionalSaveData(input);
        var raw = input.read(BULLET_DATA, CompoundTag.CODEC.listOf()).orElse(List.of());
        unreadableProgram = null;
        if (level() instanceof ServerLevel world && raw.stream().anyMatch(iota -> iota.contains("hexcasting:type"))) {
            var list = new ListTag();
            list.addAll(raw);
            iotasToCast = LegacyGunData.readProgram(list, world);
            if (iotasToCast == null) unreadableProgram = raw;
        } else {
            iotasToCast = new ArrayList<>(input.read(BULLET_DATA, IotaType.TYPED_CODEC.listOf()).orElse(List.of()));
        }
        player = input.read(PLAYER, net.minecraft.core.UUIDUtil.CODEC).orElse(null);
        var savedGun = input.read(GUN, CompoundTag.CODEC).orElseGet(CompoundTag::new);
        unreadableGun = null;
        if (level() instanceof ServerLevel world && savedGun.contains("Count")) {
            gun = LegacyGunData.restoreStack(savedGun, world);
            if (gun.isEmpty()) unreadableGun = savedGun;
            else LegacyGunData.restoreGun(gun, world);
        } else {
            gun = input.read(GUN, ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        }
        isBlockCast = input.getBooleanOr(BLOCK_CAST, false);
        shotHand = switch (input.getStringOr(SHOT_HAND, "")) {
            case "main" -> InteractionHand.MAIN_HAND;
            case "off" -> InteractionHand.OFF_HAND;
            default -> null;
        };
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (unreadableProgram != null) output.store(BULLET_DATA, CompoundTag.CODEC.listOf(), unreadableProgram);
        else output.store(BULLET_DATA, IotaType.TYPED_CODEC.listOf(), iotasToCast == null ? List.of() : iotasToCast);
        if (player != null) output.store(PLAYER, net.minecraft.core.UUIDUtil.CODEC, player);
        if (unreadableGun != null) output.store(GUN, CompoundTag.CODEC, unreadableGun);
        else if (gun != null) output.store(GUN, ItemStack.OPTIONAL_CODEC, gun);
        output.putBoolean(BLOCK_CAST, isBlockCast);
        if (shotHand != null) output.putString(SHOT_HAND, shotHand == InteractionHand.MAIN_HAND ? "main" : "off");
    }

    public void setShotHand(InteractionHand hand) {
        shotHand = hand;
    }

    @Override
    protected void onHitEntity(EntityHitResult entityHitResult) {
        if(!this.level().isClientSide() && !isBlockCast && entityHitResult.getType() == HitResult.Type.ENTITY){
            castIota(List.of(
                    new PatternIota(HexActions.ESCAPE.value().prototype()),
                    new EntityIota(entityHitResult.getEntity())
            ));
        }

    }

    @Override
    protected void onHitBlock(BlockHitResult blockHitResult) {
        super.onHitBlock(blockHitResult);
        if(isBlockCast && blockHitResult.getType() == HitResult.Type.BLOCK){
            castIota(List.of(
                    new PatternIota(HexActions.ESCAPE.value().prototype()),
                    new Vec3Iota(Vec3.atCenterOf(blockHitResult.getBlockPos()))
            ));
        }
        if(!isBlockCast){
            castIota(List.of(
                    new PatternIota(HexActions.ESCAPE.value().prototype()),
                    new NullIota()
            ));
        }
    }

    @Override
    public boolean shouldRender(double d, double e, double f) {
        return true;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return true;
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return !isBlockCast && super.canHitEntity(entity);
    }


    @Override
    public void tick() {
        super.tick();
        this.lookAt(EntityAnchorArgument.Anchor.EYES, this.getPosition(0).add(this.getDeltaMovement().scale(4)));
    }

    public void castIota(List<Iota> extension) {
        if (!(level() instanceof ServerLevel serverLevel) || isRemoved()) return;
        discard();
        if (player == null || iotasToCast == null || !(serverLevel.getPlayerByUUID(player) instanceof ServerPlayer sPlayer)) return;
        var holder = new ArrayList<>(extension);
        holder.addAll(iotasToCast);
        var hand = shotHand != null ? shotHand
            : sPlayer.getMainHandItem() == gun ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        var ctx = new BulletProjectileEnv(sPlayer, hand, this, gun, com.hakimen.hex_machina.common.items.GunData.slot(gun));
        var vm = CastingVM.empty(ctx);
        var clientView = vm.queueExecuteAndWrapIotas(holder, sPlayer.level());

        var patterns = holder.stream()
                .filter(i -> i instanceof PatternIota)
                .map(i -> ((PatternIota) i).getPattern())
                .toList();

        var packet = new MsgNewSpiralPatternsS2C(sPlayer.getUUID(), patterns, 140);
        HexAPI.instance().sendPacketToPlayer(sPlayer, packet);
        HexAPI.instance().sendPacketTracking(sPlayer, packet);

        if (clientView.getResolutionType().getSuccess()) {
            // Somehow we lost spraying particles on each new pattern, so do it here
            // this also nicely prevents particle spam on trinkets
            new ParticleSpray(sPlayer.position(), new Vec3(0.0, 1.5, 0.0), 0.4, Math.PI / 3, 30)
                    .sprayParticles(sPlayer.level(), ctx.getPigment());
        }

        var sound = HexEvalSounds.SPELL.get().sound();
        if (sound != null) {
            var soundPos = this.position();
            sPlayer.level().playSound(null, soundPos.x, soundPos.y, soundPos.z,
                    sound, SoundSource.PLAYERS, 1f, 1f);
        }
    }

    public List<Iota> getIotasToCast() {
        return iotasToCast;
    }

    public BulletProjectile setIotasToCast(List<Iota> iotasToCast) {
        this.iotasToCast = iotasToCast;
        unreadableProgram = null;
        return this;
    }

    public ItemStack getGun() {
        return gun;
    }

    public BulletProjectile setGun(ItemStack gun) {
        this.gun = gun;
        unreadableGun = null;
        return this;
    }

    public UUID getPlayer() {
        return player;
    }

    public BulletProjectile setPlayer(UUID player) {
        this.player = player;
        return this;
    }

    public boolean isBlockCast() {
        return isBlockCast;
    }

    public BulletProjectile setBlockCast(boolean blockCast) {
        isBlockCast = blockCast;
        return this;
    }
}

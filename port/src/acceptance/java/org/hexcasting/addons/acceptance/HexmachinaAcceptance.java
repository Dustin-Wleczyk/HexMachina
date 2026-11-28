package org.hexcasting.addons.acceptance;
import at.petrak.hexcasting.api.HexRegistries;
import at.petrak.hexcasting.api.casting.*;
import at.petrak.hexcasting.api.casting.arithmetic.Arithmetic;
import at.petrak.hexcasting.api.casting.eval.*;
import at.petrak.hexcasting.api.casting.eval.env.StaffCastEnv;
import at.petrak.hexcasting.api.casting.eval.vm.*;
import at.petrak.hexcasting.api.casting.iota.*;
import at.petrak.hexcasting.api.casting.math.*;
import at.petrak.hexcasting.api.utils.TreeList;
import at.petrak.hexcasting.common.lib.hex.HexActions;
import at.petrak.hexcasting.common.msgs.MsgNewSpellPatternS2C;
import com.hakimen.hex_machina.common.items.*;
import com.hakimen.hex_machina.common.items.bullets.*;
import com.hakimen.hex_machina.common.entity.*;
import com.hakimen.hex_machina.common.registry.*;
import com.hakimen.hex_machina.client.menus.GunMenu;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.common.lib.HexItems;
import at.petrak.hexcasting.api.misc.MediaConstants;



import io.netty.buffer.Unpooled;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import java.nio.file.*;
import java.util.*;

@Mod("hexmachina_acceptance")
public final class HexmachinaAcceptance {
 public HexmachinaAcceptance(){NeoForge.EVENT_BUS.addListener((ServerStartedEvent e)->{e.getServer().overworld().setChunkForced(0,0,true);e.getServer().overworld().getChunk(0,0);});NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.ServerTickEvent.Post e)->{if(e.getServer().getTickCount()==10)started(new ServerStartedEvent(e.getServer()));});}
 static void check(boolean b,String m){if(!b)throw new IllegalStateException(m);}
 @SuppressWarnings("unchecked") static Registry<ActionRegistryEntry> actions(){return (Registry<ActionRegistryEntry>)BuiltInRegistries.REGISTRY.getValue(HexRegistries.ACTION.identifier());}
 static HexPattern pattern(String id){var e=actions().getValue(Identifier.fromNamespaceAndPath("hex_machina",id));check(e!=null,"registered "+id);return e.prototype();}
 static CastingImage image(List<Iota> stack){return new CastingImage(TreeList.from(stack),0,TreeList.empty(),false,false,0,Map.of());}
 static CastingVM run(ServerPlayer p,CastingImage image,List<Iota> program,boolean success){var vm=new CastingVM(image,new StaffCastEnv(p,InteractionHand.MAIN_HAND));var result=vm.queueExecuteAndWrapIotas(program,p.level());check(result.getResolutionType().getSuccess()==success,"VM resolution "+result.getResolutionType()+" program="+program);return vm;}
 static CastingVM cast(ServerPlayer p,List<Iota> stack,HexPattern pattern,boolean success){return run(p,image(stack),List.of(new PatternIota(pattern)),success);}
 static Iota top(CastingVM vm){return vm.getImage().getStack().getLast();}
 static ListIota list(double... values){return new ListIota(Arrays.stream(values).mapToObj(v->(Iota)new DoubleIota(v)).toList());}
 static void numbers(Iota actual,double... expected){check(actual instanceof ListIota,"list result");var a=((ListIota)actual).getList();check(a.size()==expected.length,"list size "+a);for(int i=0;i<expected.length;i++)check(a.get(i).equals(new DoubleIota(expected[i])),"ordered list element "+i);}

 static ItemStack item(String id){return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("hex_machina",id)));}
 static Vec3Iota pos(int x,int y,int z){return new Vec3Iota(new Vec3(x,y,z));}
 static PatternIota action(net.minecraft.core.Holder<ActionRegistryEntry> h){return new PatternIota(h.value().prototype());}
 static void fund(ServerPlayer p){p.getInventory().clearContent();p.getInventory().setItem(9,new ItemStack(HexItems.CHARGED_AMETHYST.get(),64));}
 static void bullet(ItemStack stack,List<Iota> code){check(HexAPI.instance().findIotaHolder(stack).writeIota(new ListIota(code),false),"native bullet write through base API");}
 static HexPattern great(ServerLevel l,String id){var key=ResourceKey.create(HexRegistries.ACTION,Identifier.fromNamespaceAndPath("hex_machina",id));var pair=at.petrak.hexcasting.server.ScrungledPatternsSave.open(l).lookupReverse(key);check(pair!=null,"original per-world expose-mind tag");return new HexPattern(pair.getSecond().canonicalStartDir(),pair.getFirst());}
 static void saveItem(Path dir,String name,ItemStack stack,ServerLevel l)throws Exception {NbtIo.writeCompressed((CompoundTag)ItemStack.CODEC.encodeStart(RegistryOps.create(NbtOps.INSTANCE,l.registryAccess()),stack).getOrThrow(),dir.resolve(name));}
 static ItemStack loadItem(Path dir,String name,ServerLevel l)throws Exception {return ItemStack.CODEC.parse(RegistryOps.create(NbtOps.INSTANCE,l.registryAccess()),NbtIo.readCompressed(dir.resolve(name),NbtAccounter.unlimitedHeap())).getOrThrow();}
 void first(ServerPlayer p,ServerLevel l,Path dir)throws Exception {
  fund(p);var gun=item("hex_gun");var normal=item("amethyst_bullet");var blockBullet=item("amethyst_bullet/block_projectile");var targetBullet=item("amethyst_bullet/target_projectile");var cylinder=new ArrayList<ItemStack>(Collections.nCopies(6,ItemStack.EMPTY));cylinder.set(0,normal);cylinder.set(3,normal.copy());GunData.bullets(gun,cylinder);p.setItemInHand(InteractionHand.MAIN_HAND,gun);
  cast(p,List.of(),pattern("next_bullet"),true);check(GunData.slot(gun)==3,"next skips empty cylinder slots");cast(p,List.of(),pattern("previous_bullet"),true);check(GunData.slot(gun)==0,"previous wraps sparse cylinder");cast(p,List.of(new DoubleIota(1)),pattern("roulette"),true);check(top(cast(p,List.of(),pattern("current_bullet"),true)).equals(new DoubleIota(3)),"roulette and registered current slot");GunData.cycle(gun,1);
  var code=List.<Iota>of(action(HexActions.ESCAPE),pos(7,80,7),action(HexActions.BREAK_BLOCK));check(HexAPI.instance().findIotaHolder(gun).writeIota(new ListIota(code),false),"gun delegates actual iota write to selected bullet");l.setBlockAndUpdate(new BlockPos(7,80,7),Blocks.STONE.defaultBlockState());((HexGunItem)gun.getItem()).use(l,p,InteractionHand.MAIN_HAND);check(l.getBlockState(new BlockPos(7,80,7)).isAir(),"actual gun use casts loaded base break spell");check(GunData.slot(gun)==3,"shot advances cylinder selection");
  var wire=new RegistryFriendlyByteBuf(Unpooled.buffer(),l.registryAccess());try{ItemStack.STREAM_CODEC.encode(wire,gun);gun=ItemStack.STREAM_CODEC.decode(wire);check(GunData.bullets(gun).get(0).getItem() instanceof AmethystBulletItem&&((AmethystBulletItem)GunData.bullets(gun).get(0).getItem()).hasData(GunData.bullets(gun).get(0))&&wire.readableBytes()==0,"six slot gun/bullet iota native wire");}finally{wire.release();}p.setItemInHand(InteractionHand.MAIN_HAND,gun);var menu=new GunMenu(42,p.getInventory(),p);check(menu.slots.size()==42&&menu.slots.get(0).mayPlace(normal)&&!menu.slots.get(0).mayPlace(new ItemStack(Items.STONE)),"actual gun menu six slots and bullet filter");
  var capsule=item("entity_capsule");p.setItemInHand(InteractionHand.OFF_HAND,capsule);var pig=EntityTypes.PIG.create(l,EntitySpawnReason.COMMAND);pig.setPos(6,80,5);pig.setHealth(7);pig.setCustomName(net.minecraft.network.chat.Component.literal("CapsuleFixture"));pig.getPersistentData().putString("fixture","retained");l.addFreshEntity(pig);UUID uuid=pig.getUUID();cast(p,List.of(new EntityIota(pig)),pattern("contain"),true);check(pig.isRemoved()&&HexEntityHolder.hasEntity(capsule),"actual VM capsule captures entity");check(((BooleanIota)top(cast(p,List.of(),pattern("capsule/has_entity"),true))).getBool(),"capsule has entity pattern");saveItem(dir,"capsule.dat",capsule,l);capsule=loadItem(dir,"capsule.dat",l);p.setItemInHand(InteractionHand.OFF_HAND,capsule);cast(p,List.of(pos(9,80,5)),pattern("release"),true);var released=(net.minecraft.world.entity.LivingEntity)l.getEntity(uuid);check(released!=null&&released.isAlive()&&released.position().equals(new Vec3(9,80,5))&&released.getHealth()==7&&released.getCustomName().getString().equals("CapsuleFixture")&&released.getPersistentData().getStringOr("fixture","").equals("retained")&&!HexEntityHolder.hasEntity(capsule),"native capsule entity UUID/name/health/persistent data and consumption");
  var expose=great(l,"expose_mind");cast(p,List.of(new EntityIota(released)),expose,false);var adv=l.getServer().getAdvancements().get(Identifier.fromNamespaceAndPath("hexcasting","enlightenment"));for(var c:adv.value().criteria().keySet())p.getAdvancements().award(adv,c);fund(p);var phial=item("mind_phial");p.setItemInHand(InteractionHand.OFF_HAND,phial);cast(p,List.of(new EntityIota(released)),expose,true);check(released.hasEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(EffectRegister.EXPOSE_MIND.get())),"actual expose mind spell");released.hurtServer(l,l.damageSources().playerAttack(p),100);check(((MindPhialItem)phial.getItem()).getMedia(phial)>0,"actual death hook harvests exposed mind into phial");
  var goggles=item("scrying_goggles");double zoom=p.getAttributeValue(at.petrak.hexcasting.common.lib.HexAttributes.GRID_ZOOM);p.setItemSlot(EquipmentSlot.HEAD,goggles);p.doTick();check(p.getAttributeValue(at.petrak.hexcasting.common.lib.HexAttributes.GRID_ZOOM)>zoom,"native goggles apply equipment attribute before="+zoom+" after="+p.getAttributeValue(at.petrak.hexcasting.common.lib.HexAttributes.GRID_ZOOM));
  fund(p);p.setItemInHand(InteractionHand.MAIN_HAND,gun);bullet(blockBullet,List.of(action(HexActions.BREAK_BLOCK)));var projectile=new BulletProjectile(l,((AmethystBulletItem)blockBullet.getItem()).getAsListOfIotas(blockBullet,l),true,gun,p.getUUID());projectile.setPos(4.5,84.5,5.5);projectile.setNoGravity(true);projectile.setDeltaMovement(Vec3.ZERO);projectile.setOwner(p);l.addFreshEntity(projectile);l.setBlockAndUpdate(new BlockPos(7,84,5),Blocks.STONE.defaultBlockState());Files.writeString(dir.resolve("projectile-uuid.txt"),projectile.getUUID().toString());
  saveItem(dir,"gun.dat",gun,l);saveItem(dir,"mind-phial.dat",phial,l);check(l.getServer().getRecipeManager().byKey(ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE,Identifier.fromNamespaceAndPath("hex_machina","crafting/hex_gun"))).isPresent(),"native gun recipe loads");
 }
 void restart(ServerPlayer p,ServerLevel l,Path dir)throws Exception {
  var gun=loadItem(dir,"gun.dat",l);p.setItemInHand(InteractionHand.MAIN_HAND,gun);check(GunData.bullets(gun).get(0).getItem() instanceof AmethystBulletItem&&((AmethystBulletItem)GunData.bullets(gun).get(0).getItem()).hasData(GunData.bullets(gun).get(0)),"gun loaded bullet program survives JVM restart");var phial=loadItem(dir,"mind-phial.dat",l);check(((MindPhialItem)phial.getItem()).getMedia(phial)>0,"mind media survives JVM restart");fund(p);p.setItemInHand(InteractionHand.MAIN_HAND,gun);
  var capsule=loadItem(dir,"capsule.dat",l);var raw=capsule.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA).copyTag().getCompoundOrEmpty(HexEntityHolder.TAG_ENTITY);var entityUuid=net.minecraft.core.UUIDUtil.CODEC.parse(NbtOps.INSTANCE,raw.get("UUID")).getOrThrow();var prior=l.getEntity(entityUuid);if(prior!=null){check(!prior.isAlive(),"archived capsule UUID only conflicts with prior killed fixture entity");prior.discard();}p.setItemInHand(InteractionHand.OFF_HAND,capsule);cast(p,List.of(pos(9,80,5)),pattern("release"),true);var restored=(net.minecraft.world.entity.LivingEntity)l.getEntity(entityUuid);check(restored!=null&&restored.isAlive()&&restored.getHealth()==7&&restored.getCustomName().getString().equals("CapsuleFixture")&&restored.getPersistentData().getStringOr("fixture","").equals("retained"),"captured entity state survives full JVM through capsule component");
  var projectile=(BulletProjectile)l.getEntity(UUID.fromString(Files.readString(dir.resolve("projectile-uuid.txt"))));check(projectile!=null&&projectile.getPlayer().equals(p.getUUID())&&projectile.getIotasToCast().size()==1,"registered projectile context/program survives JVM restart");projectile.setDeltaMovement(new Vec3(1,0,0));for(int i=0;i<4&&!projectile.isRemoved();i++)projectile.tick();check(projectile.isRemoved()&&l.getBlockState(new BlockPos(7,84,5)).isAir(),"actual reloaded projectile block collision executes original stored program");

 }
 void target(ServerPlayer p,ServerLevel l)throws Exception {fund(p);var gun=item("hex_gun");p.setItemInHand(InteractionHand.MAIN_HAND,gun);
  var focus=new ItemStack(HexItems.FOCUS.get());p.setItemInHand(InteractionHand.OFF_HAND,focus);var target=EntityTypes.PIG.create(l,EntitySpawnReason.COMMAND);target.setNoAi(true);target.setNoGravity(true);target.setPos(7,84,7);l.addFreshEntity(target);var targetBullet=item("amethyst_bullet/target_projectile");bullet(targetBullet,List.of(action(HexActions.ENTITY_POS$FOOT),action(HexActions.WRITE)));var shot=new BulletProjectile(l,((AmethystBulletItem)targetBullet.getItem()).getAsListOfIotas(targetBullet,l),false,gun,p.getUUID());shot.setPos(4.5,84.5,7);shot.setNoGravity(true);shot.setDeltaMovement(new Vec3(1,0,0));shot.setOwner(p);l.addFreshEntity(shot);for(int i=0;i<5&&!shot.isRemoved();i++)shot.tick();check(shot.isRemoved()&&HexAPI.instance().findIotaHolder(focus).readIota().equals(new Vec3Iota(new Vec3(7,84,7))),"actual entity projectile collision removed="+shot.isRemoved()+" pos="+shot.position()+" delta="+shot.getDeltaMovement()+" focus="+String.valueOf(HexAPI.instance().findIotaHolder(focus).readIota())+" target="+target.position());

 }
 void started(ServerStartedEvent event){var dir=FMLPaths.GAMEDIR.get();try{var l=event.getServer().overworld();var p=new ServerPlayer(event.getServer(),l,new com.mojang.authlib.GameProfile(UUID.fromString("def9b270-fb6b-4399-b633-599c0d5ea867"),"MachinaFixture"),ClientInformation.createDefault());p.connection=FakePlayerFactory.getMinecraft(l).connection;p.connection.markClientLoaded();p.setPos(5,81,5);l.addNewPlayer(p);if(dir.getFileName().toString().contains("target"))target(p,l);else if(Files.exists(dir.resolve("projectile-uuid.txt")))restart(p,l,dir);else first(p,l,dir);Files.writeString(dir.resolve("acceptance-result.txt"),"PASS "+Files.readString(dir.resolve("expected-token.txt")));org.slf4j.LoggerFactory.getLogger("HexmachinaAcceptance").info("HEXMACHINA ACCEPTANCE PASS");}catch(Throwable t){org.slf4j.LoggerFactory.getLogger("HexmachinaAcceptance").error("HEXMACHINA ACCEPTANCE FAIL",t);try{Files.writeString(dir.resolve("acceptance-result.txt"),"FAIL "+t);}catch(Exception ignored){}}finally{event.getServer().halt(false);}}
}

package com.hakimen.hex_machina.common.utils.registration;
import net.minecraft.core.Registry;
import java.util.*;
import java.util.function.Supplier;
public class Recorder<T> {
 private final Registry<T> registry;private final net.neoforged.neoforge.registries.DeferredRegister<T> deferred;private final List<Supplier<? extends T>> values=new ArrayList<>();
 public Recorder(Registry<T> registry,String modId){this.registry=registry;this.deferred=net.neoforged.neoforge.registries.DeferredRegister.create(registry.key(),modId);}
 public <X extends T> Supplier<X> register(String name,Supplier<X> factory){var value=deferred.register(name,factory);values.add(value);return value;}
 public void registerBus(net.neoforged.bus.api.IEventBus bus){deferred.register(bus);}
 public Registry<T> getRegistry(){return registry;}
 public List<T> getHolder(){return values.stream().map(Supplier::get).map(v->(T)v).toList();}
}

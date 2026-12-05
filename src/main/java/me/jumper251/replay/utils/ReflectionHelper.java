package me.jumper251.replay.utils;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.function.Consumer;

import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.util.Vector;

import com.comphenix.protocol.utility.MinecraftReflection;
import com.comphenix.protocol.wrappers.BukkitConverters;
import com.comphenix.protocol.wrappers.EnumWrappers;
import com.comphenix.protocol.wrappers.EnumWrappers.Hand;

import me.jumper251.replay.ReplaySystem;
import me.jumper251.replay.utils.VersionUtil.VersionEnum;


public class ReflectionHelper {
	
	private static ReflectionHelper instance;

	private Class<?> materialClass;
	
	private Class<?> blockClass;
	
	private Class<?> blockDataClass;
	
	private Class<?> playerClass;

	private Class<?> entityToggleSwimEventClass;

	private Class<?> livingEntityClass;

	private Class<?> swingDescriptionClass;

	private Class<?> swingAnimationClass;

	private Class<?> swingAnimationPacketClass;

	private Class<?> vecDeltaClass;

	private Class<?> linearVecDeltaClass;

	private Class<?> positionPathClass;

	private Class<?> vec3Class;

	
	private Method matchMaterial;

	private Method materialName;
	
	private Method getBlockData;
	
	private Method blockDataGetMaterial;
	
	private Method sendTitle;

	private Method getHandle;

	private Method getCurrentSwing;

	private Method swingDescriptionHand;

	private Method linearVecDeltaX;

	private Method linearVecDeltaY;

	private Method linearVecDeltaZ;

	private Method positionPathOf;

	private Method positionPathEnd;

	private Constructor<?> swingAnimationPacket;

	private Constructor<?> linearVecDelta;

	private Object defaultSwingAnimation;
	
	private ReflectionHelper() {
		this.initializeClasses();
		
		this.initializeMethods();
	}
	
	private void initializeClasses() {
		try {
			this.materialClass = Class.forName("org.bukkit.Material");
			this.blockClass = Class.forName("org.bukkit.block.Block");
			this.blockDataClass = Class.forName("org.bukkit.block.data.BlockData");
			this.playerClass = Class.forName("org.bukkit.entity.Player");

			if (VersionUtil.isAbove(VersionEnum.V1_13)) {
				this.entityToggleSwimEventClass = Class.forName("org.bukkit.event.entity.EntityToggleSwimEvent");
			}

			if (VersionUtil.isAbove(VersionEnum.V26_3)) {
				this.livingEntityClass = Class.forName("net.minecraft.world.entity.LivingEntity");
				this.swingDescriptionClass = Class.forName("net.minecraft.world.entity.LivingEntity$SwingDescription");
				this.swingAnimationClass = Class.forName("net.minecraft.world.item.component.SwingAnimation");
				this.swingAnimationPacketClass = Class.forName("net.minecraft.network.protocol.game.ClientboundSwingAnimationPacket");
				this.vecDeltaClass = Class.forName("net.minecraft.network.protocol.game.VecDelta");
				this.linearVecDeltaClass = Class.forName("net.minecraft.network.protocol.game.VecDelta$Linear");
				this.positionPathClass = Class.forName("net.minecraft.world.entity.PositionPath");
				this.vec3Class = Class.forName("net.minecraft.world.phys.Vec3");
			}
			
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		}	
	}
	
	private void initializeMethods() {
		try {
			this.matchMaterial = this.materialClass.getMethod("matchMaterial", String.class, boolean.class);
			this.getBlockData = this.blockClass.getMethod("getBlockData");
			this.blockDataGetMaterial = this.blockDataClass.getMethod("getMaterial");
			
			if (VersionUtil.isAbove(VersionEnum.V1_17)) {
				this.sendTitle = this.playerClass.getMethod("sendTitle", String.class, String.class, int.class, int.class, int.class);
			}

			if (VersionUtil.isAbove(VersionEnum.V1_21)) {
				this.materialName = this.materialClass.getMethod("name");
			}

			if (VersionUtil.isAbove(VersionEnum.V26_3)) {
				this.getHandle = MinecraftReflection.getCraftPlayerClass().getMethod("getHandle");
				this.getCurrentSwing = this.livingEntityClass.getMethod("getCurrentSwing");
				this.swingDescriptionHand = this.swingDescriptionClass.getMethod("hand");

				this.swingAnimationPacket = this.swingAnimationPacketClass.getConstructor(int.class, EnumWrappers.getHandClass(), this.swingAnimationClass);
				this.defaultSwingAnimation = this.swingAnimationClass.getField("DEFAULT").get(null);

				this.linearVecDelta = this.linearVecDeltaClass.getConstructor(short.class, short.class, short.class);
				this.linearVecDeltaX = this.linearVecDeltaClass.getMethod("xa");
				this.linearVecDeltaY = this.linearVecDeltaClass.getMethod("ya");
				this.linearVecDeltaZ = this.linearVecDeltaClass.getMethod("za");

				this.positionPathOf = this.positionPathClass.getMethod("of", this.vec3Class);
				this.positionPathEnd = this.positionPathClass.getMethod("endPosition");
			}
			
		} catch (NoSuchMethodException e) {
			e.printStackTrace();
		} catch (SecurityException e) {
			e.printStackTrace();
		} catch (NoSuchFieldException e) {
			e.printStackTrace();
		} catch (IllegalAccessException e) {
			e.printStackTrace();
		}
	}
	
	public Object matchMaterial(String material, boolean legacy) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
		return this.matchMaterial.invoke(null, material, legacy);
	}
	
	public Object getBlockData(Block block) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
		return this.getBlockData.invoke(block);
	}
	
	public Object getBlockDataMaterial(Object blockData) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
		return this.blockDataGetMaterial.invoke(blockData);
	}

	public Object getMaterialName(Object material) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
		return this.materialName.invoke(material);
	}
	
	@SuppressWarnings("unchecked")
	public Class<? extends Event> getSwimEvent() {
		return (Class<? extends Event>) this.entityToggleSwimEventClass;
	}
	
	public void sendTitle(Player player, String title, String subtitle, int fadeIn, int stay, int fadeOut) {
		try {
			this.sendTitle.invoke(player, title, subtitle, fadeIn, stay, fadeOut);
		} catch (IllegalAccessException e) {
			e.printStackTrace();
		} catch (IllegalArgumentException e) {
			e.printStackTrace();
		} catch (InvocationTargetException e) {
			e.printStackTrace();
		}
	}
	
	@SuppressWarnings("unchecked")
	public <T extends Event> void registerEvent(Class<T> event, Listener listener, Consumer<T> handler) {
		Bukkit.getPluginManager().registerEvent(event, listener, EventPriority.MONITOR, (l, e) -> {
			if (e.getClass().equals(event)) {
				handler.accept((T) e);
			}
		}, ReplaySystem.getInstance(), true);
		
	}
	

	public Object getCurrentSwing(Player player) {
		if (this.getCurrentSwing == null) return null;

		try {
			return this.getCurrentSwing.invoke(this.getHandle.invoke(player));
		} catch (IllegalAccessException | InvocationTargetException e) {
			e.printStackTrace();
			return null;
		}
	}

	public boolean isOffHandSwing(Object swing) {
		try {
			return EnumWrappers.getHandConverter().getSpecific(this.swingDescriptionHand.invoke(swing)) == Hand.OFF_HAND;
		} catch (IllegalAccessException | InvocationTargetException e) {
			e.printStackTrace();
			return false;
		}
	}

	public Object createSwingAnimationPacket(int entityId) {
		try {
			return this.swingAnimationPacket.newInstance(entityId, EnumWrappers.getHandConverter().getGeneric(Hand.MAIN_HAND), this.defaultSwingAnimation);
		} catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
			e.printStackTrace();
			return null;
		}
	}

	public Class<?> getVecDeltaClass() {
		return this.vecDeltaClass;
	}

	public Object createVecDelta(short dx, short dy, short dz) {
		try {
			return this.linearVecDelta.newInstance(dx, dy, dz);
		} catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
			e.printStackTrace();
			return null;
		}
	}

	public short[] getVecDeltaOffsets(Object vecDelta) {
		if (vecDelta == null) return new short[3];

		if (!this.linearVecDeltaClass.isInstance(vecDelta)) {
			throw new IllegalStateException("Stepped deltas have no single offset");
		}

		try {
			return new short[] {
					(short) this.linearVecDeltaX.invoke(vecDelta),
					(short) this.linearVecDeltaY.invoke(vecDelta),
					(short) this.linearVecDeltaZ.invoke(vecDelta)
			};
		} catch (IllegalAccessException | InvocationTargetException e) {
			e.printStackTrace();
			return new short[3];
		}
	}

	public Class<?> getPositionPathClass() {
		return this.positionPathClass;
	}

	public Object createPositionPath(Vector position) {
		try {
			return this.positionPathOf.invoke(null, BukkitConverters.getVectorConverter().getGeneric(position));
		} catch (IllegalAccessException | InvocationTargetException e) {
			e.printStackTrace();
			return null;
		}
	}

	public Vector getPositionPathEnd(Object positionPath) {
		try {
			return BukkitConverters.getVectorConverter().getSpecific(this.positionPathEnd.invoke(positionPath));
		} catch (IllegalAccessException | InvocationTargetException e) {
			e.printStackTrace();
			return new Vector();
		}
	}
	
	public static ReflectionHelper getInstance() {
		if (instance == null) instance = new ReflectionHelper();
		
		return instance;
	}
	
	
}

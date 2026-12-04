/**
 * PacketWrapper - ProtocolLib wrappers for Minecraft packets
 * Copyright (C) dmulloy2 <http://dmulloy2.net>
 * Copyright (C) Kristian S. Strangeland
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package com.comphenix.packetwrapper;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import com.comphenix.protocol.events.InternalStructure;
import com.comphenix.protocol.utility.MinecraftReflection;
import me.jumper251.replay.utils.VersionUtil;
import org.bukkit.World;
import org.bukkit.entity.Entity;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import org.bukkit.util.Vector;


public class WrapperPlayServerEntityTeleport extends AbstractPacket {
	public static PacketType TYPE =
			PacketType.Play.Server.ENTITY_TELEPORT;

	static {
		// Temporary fix
		if (VersionUtil.isAbove(VersionUtil.VersionEnum.V26_3)) {
			TYPE = PacketType.Play.Server.ENTITY_POSITION_SYNC;
		} else if (VersionUtil.isAbove(VersionUtil.VersionEnum.V1_21)) {
            int id = VersionUtil.isAbove(VersionUtil.VersionEnum.V1_21_10) ? 0x23 : 0x1F;
			TYPE = new PacketType(PacketType.Protocol.PLAY, PacketType.Sender.SERVER, id, "EntityPositionSync");
		}
	}

	public WrapperPlayServerEntityTeleport() {
		super(new PacketContainer(TYPE), TYPE);
		handle.getModifier().writeDefaults();
	}

	public WrapperPlayServerEntityTeleport(PacketContainer packet) {
		super(packet, TYPE);
	}

	/**
	 * Retrieve entity ID.
	 * 
	 * @return The current EID
	 */
	public int getEntityID() {
		return handle.getIntegers().read(0);
	}


	/**
	 * Retrieve the position of the entity.
	 * Only works on 1.21.2 and above
	 *
	 * @return The current position
	 */
	public Vector getPosition() {
		if (VersionUtil.isAbove(VersionUtil.VersionEnum.V26_3)) {
			return getModernPosition();
		}

		return getStructure().getVectors().read(0);
	}

	/**
	 * Set the position and rotation of the entity.
	 * Only works on 1.21.2 and above
	 */
	public void setLocation(double x, double y, double z, float yaw, float pitch) {
		if (VersionUtil.isAbove(VersionUtil.VersionEnum.V26_3)) {
			setModernPosition(x, y, z);
			handle.getFloat().write(0, yaw);
			handle.getFloat().write(1, pitch);
			return;
		}

		InternalStructure internalStructure = getStructure();
		internalStructure.getVectors().write(0, new Vector(x, y, z));
		internalStructure.getFloat().write(0, yaw);
		internalStructure.getFloat().write(1, pitch);
	}


	public InternalStructure getStructure() {
		return handle.getStructures().getValues().get(0);
	}

	/**
	 * Set entity ID.
	 *
	 * @param value - new value.
	 */
	public void setEntityID(int value) {
		handle.getIntegers().write(0, value);
	}

	/**
	 * Retrieve the entity.
	 * 
	 * @param world - the current world of the entity.
	 * @return The entity.
	 */
	public Entity getEntity(World world) {
		return handle.getEntityModifier(world).read(0);
	}

	/**
	 * Retrieve the entity.
	 * 
	 * @param event - the packet event.
	 * @return The entity.
	 */
	public Entity getEntity(PacketEvent event) {
		return getEntity(event.getPlayer().getWorld());
	}

	public double getX() {
		return handle.getDoubles().read(0);
	}

	public void setX(double value) {
		handle.getDoubles().write(0, value);
	}

	public double getY() {
		return handle.getDoubles().read(1);
	}

	public void setY(double value) {
		handle.getDoubles().write(1, value);
	}

	public double getZ() {
		return handle.getDoubles().read(2);
	}

	public void setZ(double value) {
		handle.getDoubles().write(2, value);
	}

	/**
	 * Retrieve the yaw of the current entity.
	 * 
	 * @return The current Yaw
	 */
	public float getYaw() {
		if (VersionUtil.isAbove(VersionUtil.VersionEnum.V26_3)) {
			return handle.getFloat().read(0);
		}

		if (VersionUtil.isAbove(VersionUtil.VersionEnum.V1_21)) {
			return getStructure().getFloat().read(0);
		}

		return (handle.getBytes().read(0) * 360.F) / 256.0F;
	}

	/**
	 * Set the yaw of the current entity.
	 * 
	 * @param value - new yaw.
	 */
	public void setYaw(float value) {
		handle.getBytes().write(0, (byte) (value * 256.0F / 360.0F));
	}

	/**
	 * Retrieve the pitch of the current entity.
	 * 
	 * @return The current pitch
	 */
	public float getPitch() {
		if (VersionUtil.isAbove(VersionUtil.VersionEnum.V26_3)) {
			return handle.getFloat().read(1);
		}

		if (VersionUtil.isAbove(VersionUtil.VersionEnum.V1_21)) {
			return getStructure().getFloat().read(1);
		}

		return (handle.getBytes().read(1) * 360.F) / 256.0F;
	}

	/**
	 * Set the pitch of the current entity.
	 * 
	 * @param value - new pitch.
	 */
	public void setPitch(float value) {
		handle.getBytes().write(1, (byte) (value * 256.0F / 360.0F));
	}

	public boolean getOnGround() {
		return handle.getBooleans().read(0);
	}

	public void setOnGround(boolean value) {
		handle.getBooleans().write(0, value);
	}

	private Vector getModernPosition() {
		PositionPath.init();

		Object path = handle.getModifier().withType(PositionPath.TYPE).read(0);
		if (path == null) {
			return new Vector();
		}

		try {
			Object position = PositionPath.END.invoke(path);
			return new Vector(
					(double) PositionPath.X.invoke(position),
					(double) PositionPath.Y.invoke(position),
					(double) PositionPath.Z.invoke(position)
			);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Cannot read the 26.3 entity position packet", e);
		}
	}

	private void setModernPosition(double x, double y, double z) {
		PositionPath.init();

		try {
			Object position = PositionPath.VEC3_CONSTRUCTOR.newInstance(x, y, z);
			handle.getModifier().withType(PositionPath.TYPE).write(0, PositionPath.OF.invoke(null, position));
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Cannot write the 26.3 entity position packet", e);
		}
	}

	private static final class PositionPath {
		private static Class<?> TYPE;
		private static Constructor<?> VEC3_CONSTRUCTOR;
		private static Method OF, END, X, Y, Z;

		private static synchronized void init() {
			if (TYPE != null) return;

			try {
				TYPE = MinecraftReflection.getMinecraftClass("world.entity.PositionPath");

				Class<?> vec3Class = MinecraftReflection.getMinecraftClass("world.phys.Vec3");
				VEC3_CONSTRUCTOR = vec3Class.getConstructor(double.class, double.class, double.class);
				X = vec3Class.getMethod("x");
				Y = vec3Class.getMethod("y");
				Z = vec3Class.getMethod("z");

				OF = TYPE.getMethod("of", vec3Class);
				END = TYPE.getMethod("endPosition");
			} catch (ReflectiveOperationException e) {
				throw new IllegalStateException("Cannot access the 26.3 entity position packet", e);
			}
		}
	}
}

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
package com.comphenix.packetwrapper.v15;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import me.jumper251.replay.utils.VersionUtil;
import me.jumper251.replay.utils.VersionUtil.VersionEnum;

import org.bukkit.World;
import org.bukkit.entity.Entity;

import com.comphenix.packetwrapper.AbstractPacket;
import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.utility.MinecraftReflection;

public class WrapperPlayServerRelEntityMoveLook extends AbstractPacket {
	public static final PacketType TYPE =
			PacketType.Play.Server.REL_ENTITY_MOVE_LOOK;

	public WrapperPlayServerRelEntityMoveLook() {
		super(new PacketContainer(TYPE), TYPE);
		handle.getModifier().writeDefaults();
	}

	public WrapperPlayServerRelEntityMoveLook(PacketContainer packet) {
		super(packet, TYPE);
	}

	/**
	 * Retrieve Entity ID.
	 * <p>
	 * Notes: entity's ID
	 * 
	 * @return The current Entity ID
	 */
	public int getEntityID() {
		return handle.getIntegers().read(0);
	}

	/**
	 * Set Entity ID.
	 * 
	 * @param value - new value.
	 */
	public void setEntityID(int value) {
		handle.getIntegers().write(0, value);
	}

	/**
	 * Retrieve the entity of the painting that will be spawned.
	 * 
	 * @param world - the current world of the entity.
	 * @return The spawned entity.
	 */
	public Entity getEntity(World world) {
		return handle.getEntityModifier(world).read(0);
	}

	/**
	 * Retrieve the entity of the painting that will be spawned.
	 * 
	 * @param event - the packet event.
	 * @return The spawned entity.
	 */
	public Entity getEntity(PacketEvent event) {
		return getEntity(event.getPlayer().getWorld());
	}

	/**
	 * Retrieve DX.
	 * 
	 * @return The current DX
	 */
	public short getDx() {
		if (VersionUtil.isAbove(VersionEnum.V26_3)) {
			return getDelta()[0];
		}

		return handle.getShorts().read(0);
	}

	/**
	 * Set DX.
	 *
	 * @param value - new value.
	 */
	public void setDx(short value) {
		if (VersionUtil.isAbove(VersionEnum.V26_3)) {
			short[] delta = getDelta();
			delta[0] = value;
			setDelta(delta[0], delta[1], delta[2]);
			return;
		}

		handle.getShorts().write(0, (value));
	}

	/**
	 * Retrieve DY.
	 *
	 * @return The current DY
	 */
	public short getDy() {
		if (VersionUtil.isAbove(VersionEnum.V26_3)) {
			return getDelta()[1];
		}

		return handle.getShorts().read(1);
	}

	/**
	 * Set DY.
	 *
	 * @param value - new value.
	 */
	public void setDy(short value) {
		if (VersionUtil.isAbove(VersionEnum.V26_3)) {
			short[] delta = getDelta();
			delta[1] = value;
			setDelta(delta[0], delta[1], delta[2]);
			return;
		}

		handle.getShorts().write(1,  (value));
	}

	/**
	 * Retrieve DZ.
	 *
	 * @return The current DZ
	 */
	public short getDz() {
		if (VersionUtil.isAbove(VersionEnum.V26_3)) {
			return getDelta()[2];
		}

		return handle.getShorts().read(2);
	}

	/**
	 * Set DZ.
	 *
	 * @param value - new value.
	 */
	public void setDz(short value) {
		if (VersionUtil.isAbove(VersionEnum.V26_3)) {
			short[] delta = getDelta();
			delta[2] = value;
			setDelta(delta[0], delta[1], delta[2]);
			return;
		}

		handle.getShorts().write(2, (value));
	}

	/**
	 * Retrieve the yaw of the current entity.
	 * 
	 * @return The current Yaw
	 */
	public float getYaw() {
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

	/**
	 * Retrieve On Ground.
	 * 
	 * @return The current On Ground
	 */
	public boolean getOnGround() {
		return handle.getBooleans().read(0);
	}

	/**
	 * Set On Ground.
	 * 
	 * @param value - new value.
	 */
	public void setOnGround(boolean value) {
		handle.getBooleans().write(0, value);
	}

	private short[] getDelta() {
		Delta.init();

		Object delta = handle.getModifier().withType(Delta.TYPE).read(0);
		if (!Delta.LINEAR.isInstance(delta)) {
			return new short[3];
		}

		try {
			return new short[] {
					(short) Delta.X.invoke(delta),
					(short) Delta.Y.invoke(delta),
					(short) Delta.Z.invoke(delta)
			};
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Cannot read the 26.3 entity move packet", e);
		}
	}

	private void setDelta(short x, short y, short z) {
		Delta.init();

		try {
			handle.getModifier().withType(Delta.TYPE).write(0, Delta.CONSTRUCTOR.newInstance(x, y, z));
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Cannot write the 26.3 entity move packet", e);
		}
	}

	private static final class Delta {
		private static Class<?> TYPE, LINEAR;
		private static Constructor<?> CONSTRUCTOR;
		private static Method X, Y, Z;

		private static synchronized void init() {
			if (TYPE != null) return;

			try {
				TYPE = MinecraftReflection.getMinecraftClass("network.protocol.game.VecDelta");
				LINEAR = MinecraftReflection.getMinecraftClass("network.protocol.game.VecDelta$Linear");
				CONSTRUCTOR = LINEAR.getConstructor(short.class, short.class, short.class);
				X = LINEAR.getMethod("xa");
				Y = LINEAR.getMethod("ya");
				Z = LINEAR.getMethod("za");
			} catch (ReflectiveOperationException e) {
				throw new IllegalStateException("Cannot access the 26.3 entity move packet", e);
			}
		}
	}
}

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

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.utility.MinecraftReflection;

/**
 * Swing animation packet, added in 26.3 when swings were split off from the animate packet.
 */
public class WrapperPlayServerSwingAnimation extends AbstractPacket {
	public static final PacketType TYPE = getType();

	private static final Class<?> HAND_CLASS;
	private static final Object MAIN_HAND, OFF_HAND, DEFAULT_ANIMATION;
	private static final Constructor<?> CONSTRUCTOR;

	static {
		try {
			HAND_CLASS = MinecraftReflection.getMinecraftClass("world.InteractionHand");
			MAIN_HAND = HAND_CLASS.getField("MAIN_HAND").get(null);
			OFF_HAND = HAND_CLASS.getField("OFF_HAND").get(null);

			Class<?> animationClass = MinecraftReflection.getMinecraftClass("world.item.component.SwingAnimation");
			DEFAULT_ANIMATION = animationClass.getField("DEFAULT").get(null);

			CONSTRUCTOR = MinecraftReflection.getMinecraftClass("network.protocol.game.ClientboundSwingAnimationPacket")
					.getConstructor(int.class, HAND_CLASS, animationClass);
		} catch (ReflectiveOperationException e) {
			throw new ExceptionInInitializerError(e);
		}
	}

	public WrapperPlayServerSwingAnimation() {
		this(0, false);
	}

	public WrapperPlayServerSwingAnimation(int entityID, boolean offHand) {
		super(createPacket(entityID, offHand), TYPE);
	}

	public WrapperPlayServerSwingAnimation(PacketContainer packet) {
		super(packet, TYPE);
	}

	private static PacketType getType() {
		return PacketType.fromClass(MinecraftReflection.getMinecraftClass("network.protocol.game.ClientboundSwingAnimationPacket"));
	}

	private static PacketContainer createPacket(int entityID, boolean offHand) {
		try {
			return PacketContainer.fromPacket(CONSTRUCTOR.newInstance(entityID, offHand ? OFF_HAND : MAIN_HAND, DEFAULT_ANIMATION));
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Cannot create the 26.3 swing animation packet", e);
		}
	}

	/**
	 * Retrieve Entity ID.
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
	 * Retrieve whether the off hand is swinging.
	 *
	 * @return The current hand
	 */
	public boolean isOffHand() {
		return OFF_HAND.equals(handle.getModifier().withType(HAND_CLASS).read(0));
	}

	/**
	 * Set whether the off hand is swinging.
	 *
	 * @param value - new value.
	 */
	public void setOffHand(boolean value) {
		handle.getModifier().withType(HAND_CLASS).write(0, value ? OFF_HAND : MAIN_HAND);
	}
}

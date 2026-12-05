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

import org.bukkit.World;
import org.bukkit.entity.Entity;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.utility.MinecraftReflection;
import com.comphenix.protocol.wrappers.EnumWrappers.Hand;

import me.jumper251.replay.utils.ReflectionHelper;

/**
 * Swing animation packet, added in 26.3 when swings were split off from the animate packet.
 */
public class WrapperPlayServerSwingAnimation extends AbstractPacket {
	public static final PacketType TYPE = PacketType.fromClass(MinecraftReflection.getMinecraftClass("network.protocol.game.ClientboundSwingAnimationPacket"));

	public WrapperPlayServerSwingAnimation() {
		// Built with the real constructor, ProtocolLib has no default for the swing animation field
		super(new PacketContainer(TYPE, ReflectionHelper.getInstance().createSwingAnimationPacket(0)), TYPE);
	}

	public WrapperPlayServerSwingAnimation(PacketContainer packet) {
		super(packet, TYPE);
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
	 * Retrieve the swinging entity.
	 *
	 * @param world - the current world of the entity.
	 * @return The swinging entity.
	 */
	public Entity getEntity(World world) {
		return handle.getEntityModifier(world).read(0);
	}

	/**
	 * Retrieve the swinging entity.
	 *
	 * @param event - the packet event.
	 * @return The swinging entity.
	 */
	public Entity getEntity(PacketEvent event) {
		return getEntity(event.getPlayer().getWorld());
	}

	/**
	 * Retrieve the swinging hand.
	 *
	 * @return The current hand
	 */
	public Hand getHand() {
		return handle.getHands().read(0);
	}

	/**
	 * Set the swinging hand.
	 *
	 * @param value - new value.
	 */
	public void setHand(Hand value) {
		handle.getHands().write(0, value);
	}
}

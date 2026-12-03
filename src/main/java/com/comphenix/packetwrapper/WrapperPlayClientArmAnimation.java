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

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.utility.MinecraftReflection;
import me.jumper251.replay.utils.VersionUtil;
import me.jumper251.replay.utils.VersionUtil.VersionEnum;

public class WrapperPlayClientArmAnimation extends AbstractPacket {
	// 26.3 replaced the arm animation packet with the punch packet
	public static final PacketType TYPE = getType();

	private static PacketType getType() {
		if (!VersionUtil.isAbove(VersionEnum.V26_3)) {
			return PacketType.Play.Client.ARM_ANIMATION;
		}

		return PacketType.fromClass(MinecraftReflection.getMinecraftClass("network.protocol.game.ServerboundPunchPacket"));
	}

	public WrapperPlayClientArmAnimation() {
		super(new PacketContainer(TYPE), TYPE);
		handle.getModifier().writeDefaults();
	}

	public WrapperPlayClientArmAnimation(PacketContainer packet) {
		super(packet, TYPE);
	}
}
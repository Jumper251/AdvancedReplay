package me.jumper251.replay.utils;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Comparator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class VersionUtil {

	public static VersionEnum VERSION;

	static {
		VERSION = VersionEnum.parseVersion();
	}

	public static boolean isCompatible(VersionEnum ve){
		return VERSION.equals(ve);
	}
	
	public static boolean isAbove(VersionEnum ve) {		
		return VERSION.getOrder() >= ve.getOrder();
	}
	
	public static boolean isBelow(VersionEnum ve) {
		return VERSION.getOrder() <= ve.getOrder();
	}
	
	public static boolean isBetween(VersionEnum ve1, VersionEnum ve2) {
		return isAbove(ve1) && isBelow(ve2);
	}
	
	public static Class<?> getNmsClass(String nmsClassName) throws ClassNotFoundException {
	    return Class.forName("net.minecraft.server." + Bukkit.getServer().getClass().getPackage().getName().replace(".", ",").split(",")[3] + "." + nmsClassName);
	}
	
	public static void sendPacket(Player p, Object packet){
		try{
			Object nmsPlayer = p.getClass().getMethod("getHandle").invoke(p);
			Field playerConnectionField = nmsPlayer.getClass().getField("playerConnection");
			Object pConnection = playerConnectionField.get(nmsPlayer);
			pConnection.getClass().getMethod("sendPacket", Class.forName("net.minecraft.server." + VersionUtil.VERSION + ".Packet")).invoke(pConnection, packet);
		}catch(Exception e){
			e.printStackTrace();
		}

	}
	

	
	public enum VersionEnum {

		V1_8(1),
		V1_9(2),
		V1_10(3),
		V1_11(4),
		V1_12(5),
		V1_13(6),
		V1_14(7),
		V1_15(8),
		V1_16(9),
		V1_17(10),
		V1_18(11),
		V1_19(12),
		V1_20(13),
		V1_21(14),
        V1_21_10(15),
        V26_1(16),
        V26_2(17),
        V26_3(18);

		
		private static final Pattern VERSION_PATTERN = Pattern.compile("^(\\d+)\\.(\\d+)(?:\\.(\\d+))?");

		private int order;

		VersionEnum(int order) {
			this.order = order;
		}
		
		public int getOrder() {
			return order;
		}

        public int getPatch() {
            String[] parts = this.name().split("_");
            if (parts.length == 3) {
                return Integer.parseInt(parts[2]);
            }
            return 0;
        }

		public static VersionEnum parseVersion() {
			// Extract base version string (e.g., "1.21.1" from "1.21.1-R0.1-SNAPSHOT")
			// Spigot reports e.g. "26.3-R0.1-SNAPSHOT", Paper 26.x reports e.g. "26.3.build.273-stable"
			String version = Bukkit.getBukkitVersion();
			VersionEnum parsed = parseVersion(version);
			if (parsed != null) return parsed;

			// Log warning on startup and use the latest supported version as fallback
			Bukkit.getLogger().warning("[AdvancedReplay] Detected untested or unsupported Minecraft version: " + version + ". Falling back to latest known version.");
			return VersionEnum.values()[VersionEnum.values().length - 1];
		}

		/**
		 * Maps a Bukkit version string to the closest known VersionEnum with the same major and minor
		 * version and a patch version lower or equal to the given one.
		 *
		 * @return the matching VersionEnum or null if the version is unknown
		 */
		static VersionEnum parseVersion(String bukkitVersion) {
			Matcher matcher = VERSION_PATTERN.matcher(bukkitVersion);
			if (!matcher.find()) return null;

			String majorMinor = matcher.group(1) + "_" + matcher.group(2);
			int patch = matcher.group(3) != null ? Integer.parseInt(matcher.group(3)) : 0;

			return Arrays.stream(VersionEnum.values())
					.filter(v -> v.getMajorMinor().equals(majorMinor) && v.getPatch() <= patch)
					.max(Comparator.comparingInt(VersionEnum::getPatch))
					.orElse(null);
		}

		private String getMajorMinor() {
			String[] parts = this.name().substring(1).split("_");
			return parts[0] + "_" + parts[1];
		}

	}
}



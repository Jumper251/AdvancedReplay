package me.jumper251.replay.replaysystem.recording;

import me.jumper251.replay.ReplaySystem;
import me.jumper251.replay.replaysystem.data.types.AnimationData;
import me.jumper251.replay.utils.ReflectionHelper;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Records arm swings on 26.3 and above, where most swings are started by the server
 * without a packet from the client. Every new swing gets a new swing description.
 */
public class SwingTracker extends BukkitRunnable {

	private PacketRecorder packetRecorder;

	private Map<String, Object> lastSwings;

	public SwingTracker(PacketRecorder packetRecorder) {
		this.packetRecorder = packetRecorder;
		this.lastSwings = new HashMap<>();

		this.runTaskTimer(ReplaySystem.getInstance(), 1, 1);
	}

	@Override
	public void run() {
		for (String name : new ArrayList<>(this.packetRecorder.getRecorder().getPlayers())) {
			Player player = Bukkit.getPlayerExact(name);
			if (player == null) continue;

			boolean known = this.lastSwings.containsKey(name);
			Object swing = ReflectionHelper.getInstance().getCurrentSwing(player);
			Object lastSwing = this.lastSwings.put(name, swing);

			// The first check only stores the swing, so one already running when the recording starts is skipped
			if (known && swing != null && swing != lastSwing) {
				this.packetRecorder.addData(name, new AnimationData(ReflectionHelper.getInstance().isOffHandSwing(swing) ? 3 : 0));
			}
		}
	}

}

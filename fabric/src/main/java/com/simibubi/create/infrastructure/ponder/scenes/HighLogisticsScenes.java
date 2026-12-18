package com.simibubi.create.infrastructure.ponder.scenes;

import com.simibubi.create.foundation.ponder.SceneBuilder;
import com.simibubi.create.foundation.ponder.SceneBuildingUtil;

import net.minecraft.core.Direction;

/**
 * High-logistics and pulse-timer ponder entries. The original Fabric port shipped these items
 * without any storyboard, so hovering them in the inventory never offered the W prompt.
 *
 * The official high_logistics schematics are read from the local Create asset archive. These
 * overview scenes show the complete official machine setup and explain its purpose; the
 * long animated step-by-step scripts from the newer Ponder API still remain a separate task.
 */
public class HighLogisticsScenes {

	private static void overview(SceneBuilder scene, SceneBuildingUtil util, String id, String title, int basePlate,
		String... lines) {
		scene.title(id, title);
		scene.configureBasePlate(0, 0, basePlate);
		scene.scaleSceneView(.82f);
		scene.showBasePlate();
		scene.world.showSection(util.select.everywhere(), Direction.DOWN);
		scene.idle(25);
		for (String line : lines) {
			scene.overlay.showText(90 - Math.min(30, line.length()))
				.attachKeyFrame()
				.independent(52)
				.text(line);
			scene.idle(100 - Math.min(30, line.length()));
		}
		scene.markAsFinished();
	}

	public static void conveyor(SceneBuilder scene, SceneBuildingUtil util) {
		overview(scene, util, "chain_conveyor", "锁链传动带", 9,
			"锁链传动带可以连续运送包裹和物品，适合工厂里的跨区域物流。",
			"传动带需要动力驱动，可用扳手调整连接与方向。");
	}

	public static void frogPort(SceneBuilder scene, SceneBuildingUtil util) {
		overview(scene, util, "package_frogport", "蛙港", 9,
			"蛙港会从锁链传动带上抓取或放置包裹。",
			"手持地址牌右键蛙港可设置地址过滤，让包裹准确路由到目标。");
	}

	public static void postbox(SceneBuilder scene, SceneBuildingUtil util) {
		overview(scene, util, "postbox", "邮筒", 9,
			"邮筒是物流网络的收件端，可接收寄往指定地址的包裹。",
			"用地址牌右键可设置邮筒地址；多个同地址邮筒会共同分担收件。");
	}

	public static void packager(SceneBuilder scene, SceneBuildingUtil util) {
		overview(scene, util, "packager", "打包机", 7,
			"打包机把相邻容器中的物品打包成包裹。",
			"用扳手右键打开配置；设置地址后才能把包裹寄往物流网络。");
	}

	public static void packagerAddress(SceneBuilder scene, SceneBuildingUtil util) {
		overview(scene, util, "packager_address", "打包机与地址", 9,
			"包裹上的地址决定它会寄往哪个邮筒或蛙港。",
			"可以用地址牌或剪贴板把地址写入打包机。");
	}

	public static void repackager(SceneBuilder scene, SceneBuildingUtil util) {
		overview(scene, util, "repackager", "再打包机", 7,
			"再打包机可以拆开包裹，并按新的地址或物品重新打包。",
			"它适合处理退回、改址或分拣后需要重新发出的包裹。");
	}

	public static void stockLink(SceneBuilder scene, SceneBuildingUtil util) {
		overview(scene, util, "stock_link", "库存链接", 7,
			"把库存链接贴在容器上，可将该容器的库存接入物流网络。",
			"库存链接之间通过物品/频率匹配；用扳手可配置频率与红石模式。");
	}

	public static void stockTicker(SceneBuilder scene, SceneBuildingUtil util) {
		overview(scene, util, "stock_ticker", "库存终端", 7,
			"库存终端汇总物流网络中的库存，并可向网络请求物品。",
			"先让生物或玩家使用终端完成雇佣；再用购物清单或请求器下订单。");
	}

	public static void stockTickerAddress(SceneBuilder scene, SceneBuildingUtil util) {
		overview(scene, util, "stock_ticker_address", "库存终端与地址", 9,
			"库存终端可以读取包裹地址，并把订单寄往指定的物流地址。",
			"设置地址后，终端会把请求打包成带地址的包裹，由网络送出。");
	}

	public static void requester(SceneBuilder scene, SceneBuildingUtil util) {
		overview(scene, util, "redstone_requester", "红石请求器", 7,
			"红石请求器收到红石信号时，会向物流网络请求设定的物品。",
			"用扳手右键可配置请求的物品、数量和地址。");
	}

	public static void tableCloth(SceneBuilder scene, SceneBuildingUtil util) {
		overview(scene, util, "table_cloth", "桌布商店", 7,
			"把物品放在桌布上即可展示出售，桌布可以设定价格与地址。",
			"玩家可用购物清单批量购买；物流网络也能向桌布请求商品。");
	}

	public static void restocker(SceneBuilder scene, SceneBuildingUtil util) {
		overview(scene, util, "factory_gauge_restocker", "工厂仪表：补货", 7,
			"工厂仪表可以监控库存，并在库存不足时自动请求补货。",
			"用扳手右键配置阈值、请求数量与目标地址。");
	}

	public static void recipe(SceneBuilder scene, SceneBuildingUtil util) {
		overview(scene, util, "factory_gauge_recipe", "工厂仪表：配方", 9,
			"把物品拖入工厂仪表，可以为它设定一个合成配方。",
			"仪表会自动向网络请求配方所需的材料。");
	}

	public static void crafting(SceneBuilder scene, SceneBuildingUtil util) {
		overview(scene, util, "factory_gauge_crafting", "工厂仪表：自动合成", 9,
			"设定配方的工厂仪表会把原料放入相邻的合成器进行自动合成。",
			"合成产物会被送回网络或输出到相邻容器。");
	}

	public static void links(SceneBuilder scene, SceneBuildingUtil util) {
		overview(scene, util, "factory_gauge_links", "工厂仪表：生产连线", 9,
			"用扳手把多个工厂仪表连接成生产链。",
			"连接后的仪表可以互相请求产物，自动完成多级合成。");
	}

	public static void pulseTimer(SceneBuilder scene, SceneBuildingUtil util) {
		overview(scene, util, "pulse_timer", "脉冲计时器", 7,
			"脉冲计时器在设定的间隔发出一次红石脉冲。",
			"用扳手或滚动调整间隔；它和脉冲延长器、脉冲重复器可组合成延时电路。");
	}
}

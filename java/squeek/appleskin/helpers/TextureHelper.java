package squeek.appleskin.helpers;

import net.minecraft.resources.Identifier;

public class TextureHelper
{
	public static final Identifier MOD_ICONS = Identifier.fromNamespaceAndPath("appleskin", "textures/icons.png");
	public static final Identifier HUNGER_OUTLINE_SPRITE = Identifier.fromNamespaceAndPath("appleskin", "tooltip_hunger_outline");

	// Hunger
	public static final Identifier FOOD_EMPTY_HUNGER_TEXTURE = Identifier.withDefaultNamespace("hud/food_empty_hunger");
	public static final Identifier FOOD_HALF_HUNGER_TEXTURE = Identifier.withDefaultNamespace("hud/food_half_hunger");
	public static final Identifier FOOD_FULL_HUNGER_TEXTURE = Identifier.withDefaultNamespace("hud/food_full_hunger");
	public static final Identifier FOOD_EMPTY_TEXTURE = Identifier.withDefaultNamespace("hud/food_empty");
	public static final Identifier FOOD_HALF_TEXTURE = Identifier.withDefaultNamespace("hud/food_half");
	public static final Identifier FOOD_FULL_TEXTURE = Identifier.withDefaultNamespace("hud/food_full");

	public enum FoodType
	{
		EMPTY,
		HALF,
		FULL,
	}

	public static Identifier getFoodTexture(boolean isRotten, FoodType type)
	{
		return switch (type)
		{
			case EMPTY -> isRotten ? FOOD_EMPTY_HUNGER_TEXTURE : FOOD_EMPTY_TEXTURE;
			case HALF -> isRotten ? FOOD_HALF_HUNGER_TEXTURE : FOOD_HALF_TEXTURE;
			case FULL -> isRotten ? FOOD_FULL_HUNGER_TEXTURE : FOOD_FULL_TEXTURE;
		};
	}

	// Tooltip glyphs use 8x8 sprites instead of the 9x9 HUD sprites.
	private static final Identifier TOOLTIP_FOOD_FULL = Identifier.fromNamespaceAndPath("appleskin", "tooltip_food_full");
	private static final Identifier TOOLTIP_FOOD_HALF = Identifier.fromNamespaceAndPath("appleskin", "tooltip_food_half");
	private static final Identifier TOOLTIP_FOOD_FULL_HUNGER = Identifier.fromNamespaceAndPath("appleskin", "tooltip_food_full_hunger");
	private static final Identifier TOOLTIP_FOOD_HALF_HUNGER = Identifier.fromNamespaceAndPath("appleskin", "tooltip_food_half_hunger");

	public static Identifier getTooltipFoodTexture(boolean isRotten, FoodType type)
	{
		return switch (type)
		{
			case EMPTY -> HUNGER_OUTLINE_SPRITE;
			case HALF -> isRotten ? TOOLTIP_FOOD_HALF_HUNGER : TOOLTIP_FOOD_HALF;
			case FULL -> isRotten ? TOOLTIP_FOOD_FULL_HUNGER : TOOLTIP_FOOD_FULL;
		};
	}

	// Saturation
	private static final Identifier[] SATURATION = saturationSprites("saturation");
	private static final Identifier[] NEGATIVE_SATURATION = saturationSprites("negative_saturation");

	private static Identifier[] saturationSprites(String prefix)
	{
		Identifier[] sprites = new Identifier[5];
		for (int i = 0; i < sprites.length; i++)
			sprites[i] = Identifier.fromNamespaceAndPath("appleskin", prefix + "_" + i);
		return sprites;
	}

	public static Identifier getSaturationTexture(boolean negative, int fill)
	{
		return negative ? NEGATIVE_SATURATION[fill] : SATURATION[fill];
	}

	// Hearts
	public static final Identifier HEART_CONTAINER = Identifier.withDefaultNamespace("hud/heart/container");
	public static final Identifier HEART_HARDCORE_CONTAINER = Identifier.withDefaultNamespace("hud/heart/container_hardcore");
	public static final Identifier HEART_FULL = Identifier.withDefaultNamespace("hud/heart/full");
	public static final Identifier HEART_HARDCORE_FULL = Identifier.withDefaultNamespace("hud/heart/hardcore_full");
	public static final Identifier HEART_HALF = Identifier.withDefaultNamespace("hud/heart/half");
	public static final Identifier HEART_HARDCORE_HALF = Identifier.withDefaultNamespace("hud/heart/hardcore_half");

	public enum HeartType
	{
		CONTAINER,
		FULL,
		HALF,
	}

	public static Identifier getHeartTexture(boolean hardcore, HeartType type)
	{
		return switch (type)
		{
			case CONTAINER -> hardcore ? HEART_HARDCORE_CONTAINER : HEART_CONTAINER;
			case FULL -> hardcore ? HEART_HARDCORE_FULL : HEART_FULL;
			case HALF -> hardcore ? HEART_HARDCORE_HALF : HEART_HALF;
		};
	}
}

package com.devdroggy.twerkgrow;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries; // ต้อง Import อันนี้เพื่อดึงชื่อบล็อก

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = TwerkGrowMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CropSneakGrowHandler {

    private static final Map<UUID, Boolean> playerSneakState = new HashMap<>();

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.side.isClient() || event.phase != TickEvent.Phase.END) {
            return;
        }

        Player player = event.player;
        UUID playerId = player.getUUID();
        boolean isSneaking = player.isCrouching();
        boolean wasSneaking = playerSneakState.getOrDefault(playerId, false);

        if (isSneaking && !wasSneaking) {
            growCropsAround(player);
        }

        playerSneakState.put(playerId, isSneaking);
    }

    private static void growCropsAround(Player player) {
        Level level = player.level();
        BlockPos playerPos = player.blockPosition();

        int radius = Config.RADIUS.get();
        double chance = Config.CHANCE.get();

        // ดึงค่า Config มาเตรียมไว้
        List<? extends String> blacklist = Config.BLACKLIST.get();
        List<? extends String> whitelist = Config.WHITELIST.get();

        for (int x = -radius; x <= radius; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -radius; z <= radius; z++) {
                    BlockPos targetPos = playerPos.offset(x, y, z);
                    BlockState state = level.getBlockState(targetPos);
                    Block block = state.getBlock();

                    // 1. หาชื่อ ID ของบล็อก (เช่น minecraft:wheat)
                    ResourceLocation registryName = ForgeRegistries.BLOCKS.getKey(block);
                    String blockId = (registryName != null) ? registryName.toString() : "";

                    // 2. เช็ค Blacklist (ถ้าเจอในบัญชีดำ ให้ข้ามทันที)
                    if (blacklist.contains(blockId)) {
                        continue;
                    }

                    // 3. เช็คว่าเป็นพืชที่เรารองรับหรือไม่?
                    // เงื่อนไข: (เป็นประเภทพืชที่กำหนด OR อยู่ใน Whitelist)
                    boolean isDefaultCrop = block instanceof CropBlock ||
                            block instanceof StemBlock ||
                            block instanceof CocoaBlock ||
                            block instanceof SweetBerryBushBlock ||
                            block instanceof SaplingBlock;

                    boolean isWhitelisted = whitelist.contains(blockId);

                    // ถ้าไม่ใช่พืช และ ไม่อยู่ใน Whitelist -> ข้าม
                    if (!isDefaultCrop && !isWhitelisted) {
                        continue;
                    }

                    if (level instanceof ServerLevel serverLevel) {
                        // Logic เดิม: เช็ค Bonemeal
                        if (block instanceof BonemealableBlock crop) {
                            if (crop.isValidBonemealTarget(level, targetPos, state, level.isClientSide)) {
                                if (serverLevel.random.nextFloat() < chance) {
                                    crop.performBonemeal(serverLevel, serverLevel.random, targetPos, state);
                                    playEffects(serverLevel, targetPos);
                                }
                            }
                        }

                        // Logic เดิม: เช็คผลไม้ (Stem Age 7)
                        if (block instanceof StemBlock) {
                            if (state.getValue(StemBlock.AGE) == 7) {
                                if (serverLevel.random.nextFloat() < chance) {
                                    attemptSpawnFruit(serverLevel, targetPos, state);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ... (ส่วน playEffects และ attemptSpawnFruit เหมือนเดิม ไม่ต้องแก้ครับ) ...
    private static void playEffects(ServerLevel level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 1.0F, 0.8F + level.random.nextFloat() * 0.4F);
        if (Config.SHOW_PARTICLES.get()) {
            level.levelEvent(2005, pos, 0);
        }
    }

    private static void attemptSpawnFruit(ServerLevel level, BlockPos stemPos, BlockState stemState) {
        Block block = stemState.getBlock();
        Block fruitBlock = null;
        Block attachedStemBlock = null;

        if (block == Blocks.PUMPKIN_STEM) {
            fruitBlock = Blocks.PUMPKIN;
            attachedStemBlock = Blocks.ATTACHED_PUMPKIN_STEM;
        } else if (block == Blocks.MELON_STEM) {
            fruitBlock = Blocks.MELON;
            attachedStemBlock = Blocks.ATTACHED_MELON_STEM;
        }

        if (fruitBlock != null && attachedStemBlock != null) {
            Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(level.random);
            BlockPos fruitPos = stemPos.relative(direction);
            BlockState soilState = level.getBlockState(fruitPos.below());
            BlockState targetSpotState = level.getBlockState(fruitPos);

            if (targetSpotState.isAir() || targetSpotState.canBeReplaced() &&
                    (soilState.is(Blocks.FARMLAND) || soilState.is(Blocks.DIRT) || soilState.is(Blocks.GRASS_BLOCK))) {

                level.setBlock(fruitPos, fruitBlock.defaultBlockState(), 3);
                level.setBlock(stemPos, attachedStemBlock.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, direction), 3);
                level.setBlock(fruitPos.below(), Blocks.FARMLAND.defaultBlockState(), 3);

                playEffects(level, fruitPos);
            }
        }
    }
}
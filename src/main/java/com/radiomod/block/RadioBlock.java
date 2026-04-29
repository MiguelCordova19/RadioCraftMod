package com.radiomod.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import org.jetbrains.annotations.Nullable;
import com.radiomod.RadioMod;

public class RadioBlock extends Block implements EntityBlock {

    // Propiedad de dirección horizontal
    public static final Property<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    // Definir las formas del bloque para cada dirección
    private static final VoxelShape SHAPE_NORTH = Shapes.or(
        Block.box(3, 0, 4, 13, 8, 12),  // Cuerpo principal
        Block.box(4, 0, 0, 12, 7, 16),  // Bocinas
        Block.box(7, 8, 5, 8, 13, 6)    // Antena
    );
    
    private static final VoxelShape SHAPE_SOUTH = Shapes.or(
        Block.box(3, 0, 4, 13, 8, 12),  // Cuerpo principal
        Block.box(4, 0, 0, 12, 7, 16),  // Bocinas
        Block.box(8, 8, 10, 9, 13, 11)  // Antena
    );
    
    private static final VoxelShape SHAPE_WEST = Shapes.or(
        Block.box(4, 0, 3, 12, 8, 13),  // Cuerpo principal
        Block.box(0, 0, 4, 16, 7, 12),  // Bocinas
        Block.box(5, 8, 7, 6, 13, 8)    // Antena
    );
    
    private static final VoxelShape SHAPE_EAST = Shapes.or(
        Block.box(4, 0, 3, 12, 8, 13),  // Cuerpo principal
        Block.box(0, 0, 4, 16, 7, 12),  // Bocinas
        Block.box(10, 8, 8, 11, 13, 9)  // Antena
    );

    public RadioBlock(Properties properties) {
        super(properties);
        // Establecer el estado por defecto mirando al norte
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        // Colocar el bloque mirando en la misma dirección que el jugador
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        // Retornar la forma correcta según la dirección
        return switch (state.getValue(FACING)) {
            case NORTH -> SHAPE_WEST;
            case SOUTH -> SHAPE_EAST;
            case WEST -> SHAPE_SOUTH;
            case EAST -> SHAPE_NORTH;
            default -> SHAPE_NORTH;
        };
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RadioBlockEntity(pos, state);
    }
    
    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        
        return type == RadioMod.RADIO_BLOCK_ENTITY ? (BlockEntityTicker<T>) (BlockEntityTicker<RadioBlockEntity>) RadioBlockEntity::tick : null;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level,
                                               BlockPos pos,
                                               Player player,
                                               BlockHitResult hit) {

        // La GUI se abre automáticamente del lado del cliente
        // gracias al ClientTickEvents en RadioModClient
        return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        // Detener el audio cuando se rompe el bloque
        if (level.getBlockEntity(pos) instanceof RadioBlockEntity radioEntity) {
            radioEntity.stopAudio();
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
}

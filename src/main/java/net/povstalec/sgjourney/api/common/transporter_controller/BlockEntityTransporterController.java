package net.povstalec.sgjourney.api.common.transporter_controller;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.povstalec.sgjourney.StargateJourney;
import net.povstalec.sgjourney.api.common.transporter.ControlledTransporter;
import net.povstalec.sgjourney.common.sgjourney.TransporterInfo;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public interface BlockEntityTransporterController<ControllerEntity extends BlockEntity> extends TransporterController
{
	// Basic Info
	
	/**
	 * @return BlockPos this Transporter Controller's BlockEntity is located at
	 */
	BlockPos getBlockPos();
	
	/**
	 * @return BlockEntity of this Transporter Controller, if it currently has one, otherwise null
	 */
	@Nullable
	ControllerEntity getTransporterControllerBlockEntity();
	
	// Updating
	
	/**
	 * Updates the Transporter Controller with info from a Block Entity, typically runs as a result of {@link BlockEntityTransporterController#update()} being run
	 * @param controllerEntity The Block Entity to update the Transporter Controller with
	 */
	void updateFromBlockEntity(ControllerEntity controllerEntity);
	
	/**
	 * Updates this Transporter Controller, typically runs as a result of {@link ControlledTransporter#update()} being run
	 */
	@Override
	default void update()
	{
		controllerRun(this::updateFromBlockEntity);
	}
	
	@Override
	@Nullable default Level getLevel()
	{
		return controllerReturn(BlockEntity::getLevel, null);
	}
	
	// Functional Interface stuff
	
	/**
	 * Performs the provided operation on the Transporter Controller Block Entity received from {@link BlockEntityTransporterController#getTransporterControllerBlockEntity()} if it isn't null
	 * @param consumer Operation to perform if the Transporter Controller Block Entity isn't null
	 */
	default void controllerRun(Consumer<ControllerEntity> consumer)
	{
		ControllerEntity transporterController = getTransporterControllerBlockEntity();
		
		if(transporterController != null)
			consumer.accept(transporterController);
	}
	
	/**
	 * Performs the provided operation on the Transporter Controller Block Entity received from {@link BlockEntityTransporterController#getTransporterControllerBlockEntity()} if it isn't null,
	 * otherwise it performs the provided default action
	 * @param consumer Operation to perform if the Transporter Controller Block Entity isn't null
	 * @param defaultAction Default action to perform if the Transporter Controller Block Entity is null
	 */
	default void controllerRun(Consumer<ControllerEntity> consumer, Runnable defaultAction)
	{
		ControllerEntity transporterController = getTransporterControllerBlockEntity();
		
		if(transporterController != null)
			consumer.accept(transporterController);
		else
			defaultAction.run();
	}
	
	/**
	 * Applies the provided function to the Transporter Controller Block Entity received from {@link BlockEntityTransporterController#getTransporterControllerBlockEntity()} if it isn't null
	 * and returns its result, otherwise it returns the provided default value
	 * @param function Function to apply if the Transporter Controller Block Entity isn't null
	 * @param defaultValue Default value to return if the Transporter Controller Block Entity is null
	 */
	default <T> T controllerReturn(Function<ControllerEntity, T> function, @Nullable T defaultValue)
	{
		ControllerEntity transporterController = getTransporterControllerBlockEntity();
		
		if(transporterController != null)
			return function.apply(transporterController);
		
		return defaultValue;
	}
	
	/**
	 * Applies the provided function to the Transporter Controller Block Entity received from {@link BlockEntityTransporterController#getTransporterControllerBlockEntity()} if it isn't null
	 * and returns its result, otherwise it returns a value received from the provided supplier
	 * @param function Function to apply if the Transporter Controller Block Entity isn't null
	 * @param supplier Supplier to get the result from instead of the Transporter Controller Block Entity is null
	 */
	default <T> T controllerReturnOrSupply(Function<ControllerEntity, T> function, @NotNull Supplier<T> supplier)
	{
		ControllerEntity transporterController = getTransporterControllerBlockEntity();
		
		if(transporterController != null)
			return function.apply(transporterController);
		
		return supplier.get();
	}
	
	/**
	 * Helper function that can be provided as a parameter to {@link BlockEntityTransporterController#controllerReturnOrSupply(Function, Supplier)}
	 * when it's meant to return a {@link TransporterInfo.FeedbackMessage}, making it easier to track errors
	 * caused by the Transporter Controller Block Entity being unreachable.
	 * @return UNKNOWN_ERROR
	 */
	static TransporterInfo.FeedbackMessage noControllerBlockEntity()
	{
		StargateJourney.LOGGER.error("BlockEntityTransporterController.noTransporterControllerBlockEntity: Transporter Controller Block Entity could not be found");
		Thread.dumpStack();
		return TransporterInfo.Feedback.UNKNOWN_ERROR.withInfo();
	}
	
	/**
	 * Method that should typically be run as a result of {@link BlockEntity#onChunkUnloaded()} being run
	 */
	default void onControllerBlockEntityUnloaded() {}
	
	/**
	 * Method that should typically be run as a result of {@link BlockEntity#setRemoved()} being run
	 */
	default void onControllerBlockEntityRemoved() {}
	
	@Override
	default boolean isLoaded()
	{
		Level level = getLevel();
		if(level == null)
			return false;
		
		return level.isLoaded(getBlockPos());
	}
}

package net.povstalec.sgjourney.api.common.transporter;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.povstalec.sgjourney.StargateJourney;
import net.povstalec.sgjourney.common.sgjourney.TransporterInfo;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public interface BlockEntityTransporter<TransporterEntity extends BlockEntity> extends Transporter
{
	String COORDINATES = "Coordinates"; //TODO Change this to "coordinates"
	
	// Basic Info
	
	/**
	 * @return BlockPos this Transporter's BlockEntity is located at
	 */
	BlockPos getBlockPos();
	
	
	/**
	 * @return BlockEntity of this Transporter, if it currently has one, otherwise null
	 */
	@Nullable
	TransporterEntity getTransporterBlockEntity();
	
	// Updating
	
	/**
	 * Updates the Transporter with info from a Block Entity, typically runs as a result of {@link BlockEntityTransporter#update()} being run
	 * @param transporterEntity The Block Entity to update the Transporter with
	 */
	void updateFromBlockEntity(TransporterEntity transporterEntity);
	
	/**
	 * Updates this Transporter, typically used whenever the Transporter needs updating
	 */
	@Override
	default void update()
	{
		transporterRun(this::updateFromBlockEntity);
		updateClient();
	}
	
	// Functional Interface stuff
	
	/**
	 * Performs the provided operation on the Transporter Block Entity received from {@link BlockEntityTransporter#getTransporterBlockEntity()} if it isn't null
	 * @param consumer Operation to perform if the Transporter Block Entity isn't null
	 */
	default void transporterRun(Consumer<TransporterEntity> consumer)
	{
		TransporterEntity transporter = getTransporterBlockEntity();
		
		if(transporter != null)
			consumer.accept(transporter);
	}
	
	/**
	 * Performs the provided operation on the Transporter Block Entity received from {@link BlockEntityTransporter#getTransporterBlockEntity()} if it isn't null,
	 * otherwise it performs the provided default action
	 * @param consumer Operation to perform if the Transporter Block Entity isn't null
	 * @param defaultAction Default action to perform if the Transporter Block Entity is null
	 */
	default void transporterRun(Consumer<TransporterEntity> consumer, Runnable defaultAction)
	{
		TransporterEntity transporter = getTransporterBlockEntity();
		
		if(transporter != null)
			consumer.accept(transporter);
		else
			defaultAction.run();
	}
	
	/**
	 * Applies the provided function to the Transporter Block Entity received from {@link BlockEntityTransporter#getTransporterBlockEntity()} if it isn't null
	 * and returns its result, otherwise it returns the provided default value
	 * @param function Function to apply if the Transporter Block Entity isn't null
	 * @param defaultValue Default value to return if the Transporter Block Entity is null
	 */
	default <T> T transporterReturn(Function<TransporterEntity, T> function, @Nullable T defaultValue)
	{
		TransporterEntity transporter = getTransporterBlockEntity();
		
		if(transporter != null)
			return function.apply(transporter);
		
		return defaultValue;
	}
	
	/**
	 * Applies the provided function to the Transporter Block Entity received from {@link BlockEntityTransporter#getTransporterBlockEntity()} if it isn't null
	 * and returns its result, otherwise it returns a value received from the provided supplier
	 * @param function Function to apply if the Transporter Block Entity isn't null
	 * @param supplier Supplier to get the result from instead of the Transporter Block Entity is null
	 */
	default <T> T transporterReturnOrSupply(Function<TransporterEntity, T> function, @NotNull Supplier<T> supplier)
	{
		TransporterEntity transporter = getTransporterBlockEntity();
		
		if(transporter != null)
			return function.apply(transporter);
		
		return supplier.get();
	}
	
	/**
	 * Helper function that can be provided as a parameter to {@link BlockEntityTransporter#transporterReturnOrSupply(Function, Supplier)}
	 * when it's meant to return a {@link TransporterInfo.FeedbackMessage}, making it easier to track errors
	 * caused by the Transporter Block Entity being unreachable.
	 * @return UNKNOWN_ERROR
	 */
	static TransporterInfo.FeedbackMessage noTransporterBlockEntity()
	{
		StargateJourney.LOGGER.error("SGJourneyTransporter.noTransporterEntity: Transporter Entity could not be found");
		return TransporterInfo.Feedback.UNKNOWN_ERROR.withInfo();
	}
	
	// Stuff for handling Block Entities
	
	/**
	 * Method that should typically be run as a result of {@link BlockEntity#onChunkUnloaded()} being run
	 */
	default void onTransporterBlockEntityUnloaded() {}
	
	/**
	 * Method that should typically be run as a result of {@link BlockEntity#setRemoved()} being run
	 */
	default void onTransporterBlockEntityRemoved() {}
	
	@Override
	default boolean isLoaded()
	{
		Level level = getLevel();
		if(level == null)
			return false;
		
		return level.isLoaded(getBlockPos());
	}
}

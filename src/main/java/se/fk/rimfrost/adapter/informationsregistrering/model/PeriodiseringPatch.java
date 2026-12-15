package se.fk.rimfrost.adapter.informationsregistrering.model;

import jakarta.annotation.Nullable;
import org.immutables.value.Value;
import java.time.LocalDate;

/**
 * Fält som ska uppdateras på en periodisering. Fält som är null skickas inte och lämnas oförändrade i tjänsten.
 */
@Value.Immutable
public interface PeriodiseringPatch
{
   @Nullable
   LocalDate from();

   @Nullable
   LocalDate tom();

   @Nullable
   Double summaForPeriod();
}

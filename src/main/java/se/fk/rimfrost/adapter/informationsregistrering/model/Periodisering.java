package se.fk.rimfrost.adapter.informationsregistrering.model;

import org.immutables.value.Value;
import java.time.LocalDate;
import java.util.UUID;

@Value.Immutable
public interface Periodisering
{
   UUID id();

   int version();

   LocalDate from();

   LocalDate tom();

   double summaForPeriod();
}

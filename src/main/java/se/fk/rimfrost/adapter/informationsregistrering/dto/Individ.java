package se.fk.rimfrost.adapter.informationsregistrering.dto;

import org.immutables.value.Value;
import java.util.UUID;

@Value.Immutable
public interface Individ
{
   UUID id();

   FysiskPerson fysiskPerson();
}

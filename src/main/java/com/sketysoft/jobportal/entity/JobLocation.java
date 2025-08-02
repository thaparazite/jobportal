package com.sketysoft.jobportal.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class JobLocation {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  private String city;
  private String state;
  private String country;

  @Override
  public String toString() {
    return """
    JobLocation{
      id=%d,
      city='%s',
      state='%s',
      country='%s'
    }""".formatted(id, city, state, country);
  }// end of toString method

}// end of JobLocation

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
public class JobCompany {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  private String name;
  private String logo;

  @Override
  public String toString() {
    return """
    JobCompany{
      companyId=%d,
      name='%s',
      logo='%s'
    }""".formatted(id, name, logo);
  }// end of toString method

}// end of JobCompany

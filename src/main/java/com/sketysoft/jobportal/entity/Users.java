package com.sketysoft.jobportal.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Entity
@Table(name = "users")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Users {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private int userId;

  @Column(unique = true)
  private String email;

  @NotEmpty
  private String password;

  private boolean isActive;

  @DateTimeFormat(pattern = "dd-MM-yyyy")
  private Date registrationDate;

  @ManyToOne(cascade = CascadeType.ALL)
  @JoinColumn(name = "userTypeId", referencedColumnName = "userTypeId")
  private UsersType userTypeId;

  @Override
  public String toString() {
    return """
    Users{
      userId=%d,
      email='%s',
      password='%s',
      isActive=%b,
      registrationDate=%s,
      userTypeId=%s
    }""".formatted(userId, email, password, isActive, registrationDate, userTypeId);
  }

}

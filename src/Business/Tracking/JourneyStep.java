/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Business.Tracking;

import java.time.LocalDateTime;
/**
 *
 * @author connorcotton
 */
public record JourneyStep(LocalDateTime time, String event, String where, String by,String status, String details) { 


}
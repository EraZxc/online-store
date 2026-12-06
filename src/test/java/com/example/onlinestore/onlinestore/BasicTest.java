package com.example.onlinestore.onlinestore;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

 class BasicTest {
     @Test
     @DisplayName("проверка сложения")
     void testAddiction(){

         int a = 10;
         int b = 20;

         int result = a + b;

         assertEquals(30,result);
     }
}

package com.pinder.app.tags

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test

class TagsObjectTest {
    //checkint Equals method in TagsObject
    @Test
    fun isTagsObjectEqual_identicalProperties_returnTrue() {
        //Arrange
        val tag1 = TagsObject("tag1", "male", "18", "25", "100")
        val tag2 = TagsObject("tag1", "male", "18", "25", "100")
        //Act
        //Assert
        assertEquals(tag1, tag2)
        System.out.println("Tags are equals! ")
    }

    @Test
    fun isTagObjectEqual_differentTagNames_returnFalse() {
        //Arrange
        val tag1 = TagsObject("tag1", "male", "18", "25", "100")
        val tag2 = TagsObject("tag2", "male", "18", "25", "100")
        //Act
        //Assert
        assertNotEquals(tag1, tag2)
        System.out.println("Tags are not equals! Different tag names!")
    }

    @Test
    fun isTagObjectEqual_differentGender_returnFalse() {
        //Arrange
        val tag1 = TagsObject("tag1", "male", "18", "25", "100")
        val tag2 = TagsObject("tag1", "female", "18", "25", "100")
        //Act
        //Assert
        assertNotEquals(tag1, tag2)
        System.out.println("Tags are not equals! Different genders!")
    }
    @Test
    fun isTagObjectEqual_differentAgeMin_returnFalse() {
        //Arrange
        val tag1 = TagsObject("tag1", "male", "18", "25", "100")
        val tag2 = TagsObject("tag1", "male", "19", "25", "100")
        //Act
        //Assert
        assertNotEquals(tag1, tag2)
        System.out.println("Tags are not equals! Different minimum ages!")
    }

    @Test
    fun isTagObjectEqual_differentAgeMax_returnFalse() {
        //Arrange
        val tag1 = TagsObject("tag1", "male", "18", "25", "100")
        val tag2 = TagsObject("tag1", "male", "18", "30", "100")
        //Act
        //Assert
        assertNotEquals(tag1, tag2)
        System.out.println("Tags are not equals! Different maximum ages!")
    }

    @Test
    fun isTagObjectEqual_differentDistance_returnFalse() {
        //Arrange
        val tag1 = TagsObject("tag1", "male", "18", "25", "100")
        val tag2 = TagsObject("tag1", "male", "18", "25", "1000")
        //Act
        //Assert
        assertNotEquals(tag1, tag2)
        System.out.println("Tags are not equals! Different distance ages!")
    }
    @Test
    fun isTagObjectEqual_differentNameAndDistance_returnFalse() {
        //Arrange
        val tag1 = TagsObject("tag1", "male", "18", "25", "100")
        val tag2 = TagsObject("tag2", "male", "18", "25", "1000")
        //Act
        //Assert
        assertNotEquals(tag1, tag2)
        System.out.println("Tags are not equals! Different name and distance ages!")
    }
}

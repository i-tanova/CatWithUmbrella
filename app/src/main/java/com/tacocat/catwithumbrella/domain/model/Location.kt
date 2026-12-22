package com.tacocat.catwithumbrella.domain.model

data class Location(val latitude: Double, val longitude: Double)

data class ResolvedLocation(val location: Location, val isFresh: Boolean)

package com.example.pickly.content.repository

import com.example.pickly.content.domain.Item
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface ItemRepository : JpaRepository<Item, UUID>

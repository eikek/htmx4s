package htmx4s.http4s.headers

import org.http4s.implicits.*

import munit.FunSuite

class LocationContextTest extends FunSuite:

  test("render"):
    val ctx = LocationContext(uri"/test", source = Some("#my"))
    val str = ctx.render
    val decoded = LocationContext.parse(str)
    assertEquals(decoded, Right(ctx))

  test("render all fields"):
    val ctx = LocationContext(
      uri"/search",
      source = Some("#src"),
      event = Some("click"),
      target = Some("#results"),
      swap = Some("innerHTML"),
      select = Some("#matches"),
      selectOOB = Some("#count"),
      push = Some("false"),
      replace = Some("/search?q=a")
    )
    assertEquals(LocationContext.parse(ctx.render), Right(ctx))

  test("parse select and selectOOB"):
    val str = """{"path":"/a", "select":"#s", "selectOOB":"#o"}"""
    assertEquals(
      LocationContext.parse(str),
      Right(LocationContext(uri"/a", select = Some("#s"), selectOOB = Some("#o")))
    )

  test("parse requires 'path'"):
    val str = """{"source":"#my"}"""
    assert(LocationContext.parse(str).isLeft)

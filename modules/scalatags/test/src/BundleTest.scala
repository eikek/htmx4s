package htmx4s.scalatags

import htmx4s.constants.SwapStyle
import htmx4s.scalatags.Bundle.{*, given}

import munit.FunSuite

class BundleTest extends FunSuite:

  test("inheritance modifiers"):
    assertEquals(
      body(attr.hxBoost.inherited := "true").render,
      """<body hx-boost:inherited="true"></body>"""
    )
    assertEquals(
      div(attr.hxInclude.append := ".extra").render,
      """<div hx-include:append=".extra"></div>"""
    )
    assertEquals(
      form(attr.hxInclude.inheritedAppend := ".extra").render,
      """<form hx-include:inherited:append=".extra"></form>"""
    )

  test("inheritance with typed values"):
    assertEquals(
      div(attr.hxSwap.inherited := SwapStyle.OuterHtml).render,
      """<div hx-swap:inherited="outerHTML"></div>"""
    )

  test("hx-status"):
    assertEquals(
      button(hxStatus(422) := "target:#errors", hxStatus("5xx") := "swap:none").render,
      """<button hx-status:422="target:#errors" hx-status:5xx="swap:none"></button>"""
    )

"""Require complete resource coverage in the app's declared supported languages."""
from pathlib import Path
import re
import unittest
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / "manager/src/main/res"
BASELINE = ROOT / "manager/lint-baseline.xml"
ANDROID = "{http://schemas.android.com/apk/res/android}"
# Android's historical language alias in and current alias id represent Indonesian.
# The two Chinese script variants combine script/region resources, as Android does.
LOCALE_FOLDERS = {
    "en": ("values",),
    "zh-Hans": ("values-zh", "values-zh-rCN"),
    "zh-Hant": ("values-b+zh+Hant", "values-zh-rTW"),
    "id": ("values-id", "values-in"),
    **{language: (f"values-{language}",) for language in
       ("ar", "bo", "hi", "ja", "ko", "ru", "tr", "ug")},
}


def resources(folders):
    result = {}
    for folder in folders:
        for path in sorted((RES / folder).glob("*.xml")):
            for node in ET.parse(path).getroot():
                if node.tag not in ("string", "plurals", "string-array"):
                    continue
                if node.get("translatable") == "false":
                    continue
                # Resource-reference arrays inherit the independently localized strings.
                if node.tag == "string-array" and all(
                    (item.text or "").startswith("@string/") for item in node
                ):
                    continue
                key = (node.tag, node.get("name"))
                result[key] = node
    return result


class SupportedLocaleTests(unittest.TestCase):
    def test_all_declared_languages_cover_default_resources(self):
        declared = {
            element.get(ANDROID + "name")
            for element in ET.parse(RES / "xml/monetsu_locales.xml").getroot()
        }
        self.assertEqual(declared, set(LOCALE_FOLDERS))
        required = resources(("values",))
        for locale, folders in LOCALE_FOLDERS.items():
            with self.subTest(locale=locale):
                translated = resources(folders)
                self.assertEqual(set(required) - set(translated), set())
                for key, node in required.items():
                    if key[0] == "plurals":
                        items = translated[key]
                        self.assertIn("other", {item.get("quantity") for item in items})

    def test_format_arguments_match_in_all_declared_languages(self):
        # Include arguments in styled links as well as plain and CDATA text.
        def arguments(node):
            if node.get("formatted") == "false":
                return set()
            content = ET.tostring(node, encoding="unicode").replace("%%", "")
            return set(re.findall(r"%(?:([0-9]+)\$)?[-#+0,(]*[0-9]*(?:\.[0-9]+)?([a-zA-Z])", content))

        required = resources(("values",))
        for locale, folders in LOCALE_FOLDERS.items():
            translated = resources(folders)
            for key, node in required.items():
                if key[0] != "string" or node.get("formatted") == "false":
                    continue
                with self.subTest(locale=locale, resource=key[1]):
                    self.assertEqual(arguments(node), arguments(translated[key]))

    def test_lint_baseline_only_contains_existing_translation_debt(self):
        entries = list(ET.parse(BASELINE).getroot())
        self.assertTrue(entries)
        self.assertLessEqual(len(entries), 880)
        for entry in entries:
            self.assertEqual(entry.get("id"), "MissingTranslation")
            self.assertIn("is not translated", entry.get("message", ""))
            for location in entry.findall("location"):
                self.assertTrue(location.get("file", "").startswith("src/main/res/values/"))

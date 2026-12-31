package com.monetcarlos.monetsu.manager

import org.junit.Assert.*
import org.junit.Test

class DockPagesTest {
    @Test fun titleMatchesTheServiceCard() {
        assertEquals(R.string.app_name, homeTitle(false))
        assertEquals(R.string.ms_home_pro, homeTitle(true))
    }

    @Test fun adjacentPagesStayOneViewportApartWhileSeekingOrCancelling() {
        for (page in DockTab.entries.filter { it != DockTab.HOME }) {
            for (i in 0..100) {
                val progress = i / 100f
                val dx = dockTranslation(page.page, 1f - progress)
                assertEquals(progress, dx, 1e-6f)
                assertEquals(1f, dx - dockTranslation(DockTab.HOME.page, progress), 1e-6f)
            }
        }
    }

    @Test fun switchingKeepsAppsAndOnlyExplicitRefreshRebuildsIt() {
        val pages = DockPageCache()
        val apps = DockTab.APPS.page
        val home = DockTab.HOME.page
        pages.add(apps)
        val revision = pages.revision(apps)
        repeat(3) { DockTab.entries.forEach { pages.add(it.page) } }
        assertTrue(pages.contains(apps))
        assertEquals(revision, pages.revision(apps))
        assertNotSame(pages.registry(home), pages.registry(apps))
        pages.rebuildApps()
        assertEquals(revision + 1, pages.revision(apps))
        assertEquals(0, pages.revision(home))
        pages.releaseExcept(apps)
        assertTrue(pages.contains(apps))
        assertFalse(pages.contains(home))
    }
}

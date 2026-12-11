package tech.hookin.hookintech.app.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import tech.hookin.hookintech.app.LocalStillness
import tech.hookin.hookintech.app.LocalWindow
import tech.hookin.hookintech.app.Palette
import tech.hookin.hookintech.app.frame.PageShell
import tech.hookin.hookintech.app.ui.Accordion
import tech.hookin.hookintech.app.ui.BeforeAfter
import tech.hookin.hookintech.app.ui.Grid
import tech.hookin.hookintech.app.ui.LinkButton
import tech.hookin.hookintech.app.ui.MarkedWords
import tech.hookin.hookintech.app.ui.ParallaxPicture
import tech.hookin.hookintech.app.ui.PictureView
import tech.hookin.hookintech.app.ui.Size
import tech.hookin.hookintech.app.ui.Title
import tech.hookin.hookintech.app.ui.Words
import tech.hookin.hookintech.app.ui.opens
import tech.hookin.hookintech.content.Designs
import tech.hookin.hookintech.content.LifeContent
import tech.hookin.hookintech.content.Link
import tech.hookin.hookintech.content.Page
import tech.hookin.hookintech.content.Passage
import tech.hookin.hookintech.content.PoliticsContent
import tech.hookin.hookintech.content.Target
import tech.hookin.hookintech.content.Vision
import tech.hookin.hookintech.content.VisionProject
import tech.hookin.hookintech.content.Visions

private val shape = RoundedCornerShape(12.dp)
private val CARD = 264.dp

/** How far a card that is not in the middle turns away, in degrees. */
private const val TURN = 16f

@Composable
fun VisionsPage() = PageShell(Visions.TITLE, Visions.INTRO) {
    Column(verticalArrangement = Arrangement.spacedBy(64.dp)) {
        VisionPager()
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Title(Visions.ALL_PROJECTS, Size.XL3)
            for (vision in Visions.all) for (project in vision.projects) if (project.isToCome) ProjectCard(project)
        }
    }
}

/** The visions in a row to swipe through. */
@Composable
private fun VisionPager() {
    val state = rememberPagerState { Visions.all.size }
    val isStill = LocalStillness.current
    HorizontalPager(state, pageSize = PageSize.Fixed(CARD), pageSpacing = 16.dp) { index ->
        val vision = Visions.all[index]
        Column(
            Modifier
                .graphicsLayer {
                    val away = (index - state.currentPage - state.currentPageOffsetFraction).coerceIn(-1.5f, 1.5f)
                    if (!isStill) rotationY = -away * TURN
                }
                .fillMaxWidth()
                .clip(shape)
                .background(Palette.panel)
                .border(1.dp, Palette.edge, shape)
                .opens(Target.To(vision.page)),
        ) {
            PictureView(vision.picture, Modifier.fillMaxWidth().aspectRatio(0.9f))
            Column(Modifier.padding(20.dp), Arrangement.spacedBy(6.dp)) {
                Words("${index + 1} / ${Visions.all.size}", Size.SM, Palette.bark)
                Words(vision.name, color = Palette.spring)
                Title(vision.headline, Size.XL2)
            }
        }
    }
}

@Composable
fun VisionPage(vision: Vision) = PageShell(vision.headline, vision.summary) {
    val isWide = LocalWindow.current.isWide
    Column(verticalArrangement = Arrangement.spacedBy(56.dp)) {
        val frame = Modifier.fillMaxWidth().aspectRatio(if (isWide) 1.8f else 1f).clip(shape)
        if (vision.page == Page.Energy) EnergyPictures(vision, frame) else ParallaxPicture(vision.picture, frame)
        if (vision.page == Page.HookedOnLife) Dedication()
        for ((act, text) in Visions.acts.zip(vision.acts)) Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Words(act.name, color = Palette.spring)
            Title(text, Size.XL2)
        }
        Special(vision)
        if (vision.page != Page.Knowledge) StartingPoints(vision)
        vision.link?.let { LinkButton(it) }
        for (project in vision.projects) ProjectCard(project)
        val next = Visions.after(vision)
        LinkButton(Link("${Visions.NEXT}: ${next.name}", next.page))
    }
}

@Composable
private fun EnergyPictures(vision: Vision, frame: Modifier) = BeforeAfter(
    Visions.ENERGY_SLIDER,
    frame,
    before = { PictureView(Visions.coal, Modifier.fillMaxWidth().then(frame)) },
    after = { PictureView(vision.largePicture, Modifier.fillMaxWidth().then(frame)) },
)

/** What only this vision has. */
@Composable
private fun Special(vision: Vision) = when (vision.page) {
    Page.Knowledge -> Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Title(Visions.STARTING_POINTS, Size.XL3)
        Accordion(
            Visions.shelf.map { Passage(it.title, it.text) },
            color = { Palette.panel },
            openHeight = 280,
            picture = { Visions.shelf[it].picture },
        )
    }
    Page.HookedOnLife -> Life()
    Page.Politichiv -> Archive()
    Page.Food -> Passages(Visions.FARM, Visions.farm)
    Page.Creativity -> Showroom()
    else -> Unit
}

@Composable
private fun StartingPoints(vision: Vision) = Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
    Words(Visions.STARTING_POINTS, color = Palette.spring)
    Grid(vision.startingPoints, if (LocalWindow.current.isWide) 2 else 1, 8.dp) { MarkedWords(it, gap = 12.dp) }
}

@Composable
private fun Dedication() = Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Title(LifeContent.DEDICATION, Size.XL2)
    Words(LifeContent.MOTTO, color = Palette.spring)
    Words(LifeContent.INTRO, Size.LG, isRelaxed = true)
}

@Composable
private fun Life() = Column(verticalArrangement = Arrangement.spacedBy(56.dp)) {
    Passages(LifeContent.MODEL, LifeContent.features)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Title(LifeContent.GOALS, Size.XL3)
        for (goal in LifeContent.goals) MarkedWords(goal, gap = 12.dp)
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Title(LifeContent.ACCESS, Size.XL3)
        Words(LifeContent.ACCESS_INTRO, isRelaxed = true)
        for (measures in LifeContent.measures) {
            Title(measures.title, Size.XL, modifier = Modifier.padding(top = 12.dp))
            for (item in measures.items) MarkedWords(item, gap = 12.dp)
        }
    }
}

@Composable
private fun Archive() = Column(verticalArrangement = Arrangement.spacedBy(56.dp)) {
    for (drawer in PoliticsContent.drawers) Passages(drawer.title, drawer.files, drawer.text)
    Passages(PoliticsContent.STEPS, PoliticsContent.steps.mapIndexed { index, step -> Passage("${index + 1}. ${step.title}", step.text) })
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Title(PoliticsContent.JOIN_INTRO, Size.XL2)
        LinkButton(Link(PoliticsContent.JOIN, Target.email), isPrimary = true)
    }
}

@Composable
private fun Showroom() = Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
    Title(Designs.TITLE, Size.XL3)
    Words(Designs.INTRO, isRelaxed = true)
    Accordion(
        Designs.all.map { Passage(it.name, "${it.description}\n\n${Designs.ASK}: ${it.prompt}") },
        color = { Palette.panel },
        openHeight = 330,
        picture = { Designs.all[it].picture },
    )
}

/** Cards below a heading. */
@Composable
private fun Passages(title: String, passages: List<Passage>, intro: String? = null) =
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Title(title, Size.XL3)
        if (intro != null) Words(intro, isRelaxed = true)
        Grid(passages, if (LocalWindow.current.isLarge) 2 else 1, 16.dp) { passage ->
            Column(
                Modifier.fillMaxWidth().clip(shape).background(Palette.raised).padding(20.dp),
                Arrangement.spacedBy(6.dp),
            ) {
                Title(passage.title, Size.XL)
                Words(passage.text, isRelaxed = true)
            }
        }
    }

@Composable
private fun ProjectCard(project: VisionProject) = Column(
    Modifier.fillMaxWidth().clip(shape).background(Palette.panel).border(1.dp, Palette.edge, shape).padding(24.dp),
    Arrangement.spacedBy(8.dp),
) {
    if (project.isToCome) Words(Visions.TO_COME, Size.SM, Palette.bark)
    Title(project.name, Size.XL2)
    Words(project.description, isRelaxed = true)
    project.link?.let { LinkButton(it) }
}

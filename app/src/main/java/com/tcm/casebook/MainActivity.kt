@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tcm.casebook.ui.component.AppDrawer
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.LocalDrawerState
import com.tcm.casebook.ui.component.LocalNavBarHeight
import com.tcm.casebook.ui.screen.*
import com.tcm.casebook.ui.theme.CaseBookTheme

class MainActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // 使用 Compose 的 WindowInsets 实时获取导航栏高度，可响应经典导航键/手势切换
            val navBarHeight = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            CompositionLocalProvider(LocalNavBarHeight provides navBarHeight) {
            CaseBookTheme {
                val navController = rememberNavController()
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val currentBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = currentBackStackEntry?.destination?.route

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    gesturesEnabled = currentRoute == "home",
                    scrimColor = Color.Black.copy(alpha = 0.5f),
                    drawerContent = {
                        AppDrawer(
                            navController = navController,
                            drawerState = drawerState
                        )
                    }
                ) {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        CompositionLocalProvider(LocalDrawerState provides drawerState) {
                            NavHost(navController = navController, startDestination = "home") {
                                composable("home") { HomeScreen(navController) }
                                composable("patients") { PatientListScreen(navController) }
                                composable("quick_revisit") { QuickRevisitScreen(navController) }
                                composable(
                                    route = "tongue_history/{patientId}",
                                    arguments = listOf(
                                        androidx.navigation.navArgument("patientId") {
                                            type = androidx.navigation.NavType.LongType
                                        }
                                    )
                                ) { backStack ->
                                    val patientId = backStack.arguments?.getLong("patientId") ?: 0L
                                    TongueHistoryScreen(navController, patientId)
                                }
                                composable("recent_visits") { RecentVisitsScreen(navController) }
                                composable("patient_detail/{patientId}") { backStack ->
                                    val patientId = backStack.arguments?.getString("patientId")?.toLongOrNull() ?: 0L
                                    PatientDetailScreen(navController, patientId)
                                }
                                composable("patient_edit/{patientId}") { backStack ->
                                    val patientId = backStack.arguments?.getString("patientId")?.toLongOrNull() ?: 0L
                                    PatientEditScreen(navController, patientId)
                                }
                                composable(
                                    route = "visit_workshop?visitId={visitId}&patientId={patientId}&templateId={templateId}&followUp={followUp}",
                                    arguments = listOf(
                                        androidx.navigation.navArgument("visitId") {
                                            type = androidx.navigation.NavType.LongType
                                            defaultValue = 0L
                                        },
                                        androidx.navigation.navArgument("patientId") {
                                            type = androidx.navigation.NavType.LongType
                                            defaultValue = 0L
                                        },
                                        androidx.navigation.navArgument("templateId") {
                                            type = androidx.navigation.NavType.LongType
                                            defaultValue = 0L
                                        },
                                        androidx.navigation.navArgument("followUp") {
                                            type = androidx.navigation.NavType.IntType
                                            defaultValue = 0
                                        }
                                    )
                                ) { backStack ->
                                    val visitId = backStack.arguments?.getLong("visitId") ?: 0L
                                    val patientId = backStack.arguments?.getLong("patientId") ?: 0L
                                    val templateId = backStack.arguments?.getLong("templateId") ?: 0L
                                    val followUp = backStack.arguments?.getInt("followUp") ?: 0
                                    VisitWorkshopScreen(navController, visitId, patientId, templateId, followUp == 1)
                                }
                                composable("cases") { CaseLibraryScreen(navController) }
                                composable("community") { CommunityScreen(navController) }
                                composable("auth") { AuthScreen(navController) }
                                composable(
                                    route = "post_detail/{postId}",
                                    arguments = listOf(
                                        androidx.navigation.navArgument("postId") {
                                            type = androidx.navigation.NavType.LongType
                                        }
                                    )
                                ) { backStack ->
                                    val postId = backStack.arguments?.getLong("postId") ?: 0L
                                    PostDetailScreen(navController, postId)
                                }
                                composable(
                                    route = "post_edit/{postId}",
                                    arguments = listOf(
                                        androidx.navigation.navArgument("postId") {
                                            type = androidx.navigation.NavType.LongType
                                            defaultValue = 0L
                                        }
                                    )
                                ) { backStack ->
                                    val postId = backStack.arguments?.getLong("postId") ?: 0L
                                    PostEditScreen(navController, postId)
                                }
                                composable(
                                    route = "user_profile/{userId}",
                                    arguments = listOf(
                                        androidx.navigation.navArgument("userId") {
                                            type = androidx.navigation.NavType.StringType
                                        }
                                    )
                                ) { backStack ->
                                    val userId = backStack.arguments?.getString("userId") ?: ""
                                    UserProfileScreen(navController, userId)
                                }
                                composable("classic") { ClassicScreen(navController) }
                                composable("doctors") { DoctorsScreen(navController) }
                                composable(
                                    "doctor_detail/{doctorName}",
                                    arguments = listOf(
                                        androidx.navigation.navArgument("doctorName") {
                                            type = androidx.navigation.NavType.StringType
                                        }
                                    )
                                ) { backStack ->
                                    DoctorDetailScreen(
                                        navController = navController,
                                        doctorName = backStack.arguments?.getString("doctorName") ?: ""
                                    )
                                }
                                composable(
                                    "classic_cases?initialTab={initialTab}",
                                    arguments = listOf(
                                        androidx.navigation.navArgument("initialTab") {
                                            type = androidx.navigation.NavType.IntType
                                            defaultValue = 0
                                        }
                                    )
                                ) { backStack ->
                                    ClassicCasesScreen(
                                        navController = navController,
                                        initialTab = backStack.arguments?.getInt("initialTab") ?: 0
                                    )
                                }
                                composable(
                                    "famous_case_detail/{caseId}",
                                    arguments = listOf(
                                        navArgument("caseId") { type = NavType.LongType },
                                        navArgument("highlight") {
                                            type = NavType.StringType
                                            defaultValue = ""
                                        }
                                    )
                                ) { backStack ->
                                    FamousCaseDetailScreen(
                                        navController = navController,
                                        caseId = backStack.arguments?.getLong("caseId") ?: 0L,
                                        highlightKeyword = backStack.arguments?.getString("highlight") ?: ""
                                    )
                                }
                                composable(
                                    "famous_case_edit/{caseId}",
                                    arguments = listOf(navArgument("caseId") { type = NavType.LongType })
                                ) { backStack ->
                                    FamousCaseEditScreen(
                                        navController = navController,
                                        caseId = backStack.arguments?.getLong("caseId")
                                    )
                                }
                                composable("famous_case_edit") { FamousCaseEditScreen(navController) }
                                composable("favorite_formula") { FavoriteFormulaScreen(navController) }
                                composable("case_search") { CaseSearchScreen(navController) }
                                composable("case_detail/{caseId}") { backStack ->
                                    val caseId = backStack.arguments?.getString("caseId")?.toLongOrNull() ?: 0L
                                    CaseDetailScreen(navController, caseId)
                                }
                                composable(
                                    route = "case_edit/{visitId}/{templateId}",
                                    arguments = listOf(
                                        androidx.navigation.navArgument("templateId") { defaultValue = 0L }
                                    )
                                ) { backStack ->
                                    val visitId = backStack.arguments?.getString("visitId")?.toLongOrNull() ?: 0L
                                    val templateId = backStack.arguments?.getString("templateId")?.toLongOrNull() ?: 0L
                                    CaseEditScreen(navController, visitId, templateId)
                                }
                                composable("template_select/{visitId}") { backStack ->
                                    val visitId = backStack.arguments?.getString("visitId")?.toLongOrNull() ?: 0L
                                    TemplateSelectScreen(navController, visitId)
                                }
                                composable("template_manager") { TemplateManagerScreen(navController) }
                                composable("tag_manager/{type}") { backStack ->
                                    val type = backStack.arguments?.getString("type") ?: "syndrome"
                                    TagManagerScreen(navController, type)
                                }
                                composable(
                                    route = "knowledge?initialTab={initialTab}",
                                    arguments = listOf(
                                        androidx.navigation.navArgument("initialTab") {
                                            type = androidx.navigation.NavType.StringType
                                            defaultValue = ""
                                        }
                                    )
                                ) { backStack ->
                                    KnowledgeWorkshopScreen(
                                        navController,
                                        backStack.arguments?.getString("initialTab") ?: ""
                                    )
                                }
                                composable("herb_edit/{herbId}") { backStack ->
                                    val herbId = backStack.arguments?.getString("herbId")?.toLongOrNull() ?: 0L
                                    HerbEditScreen(navController, herbId)
                                }
                                composable("formula_edit/{formulaId}") { backStack ->
                                    val formulaId = backStack.arguments?.getString("formulaId")?.toLongOrNull() ?: 0L
                                    FormulaEditScreen(navController, formulaId)
                                }
                                composable("quote_edit/{quoteId}") { backStack ->
                                    val quoteId = backStack.arguments?.getString("quoteId")?.toLongOrNull() ?: 0L
                                    QuoteEditScreen(navController, quoteId)
                                }
                                composable("patent_medicines") { PatentMedicineListScreen(navController) }
                                composable("patent_medicine_edit/{medicineId}") { backStack ->
                                    val medicineId = backStack.arguments?.getString("medicineId")?.toLongOrNull() ?: 0L
                                    PatentMedicineEditScreen(navController, medicineId)
                                }
                                composable("drug_library") { DrugLibraryScreen(navController) }
                                composable("herb_library") { HerbLibraryScreen(navController) }
                                composable("formula_library") { FormulaLibraryScreen(navController) }
                                composable("meridian_acupoint") { MeridianAcupointScreen(navController) }
                                composable("drug_detail/{drugId}") { backStack ->
                                    val drugId = backStack.arguments?.getString("drugId")?.toLongOrNull() ?: 0L
                                    DrugDetailScreen(navController, drugId)
                                }
                                composable("book_shelf") { EbookShelfScreen(navController) }
                                composable("book_catalog/{bookId}") { backStack ->
                                    val bookId = backStack.arguments?.getString("bookId")?.toLongOrNull() ?: 0L
                                    BookCatalogScreen(navController, bookId)
                                }
                                composable("book_reader/{bookId}/{chapterId}") { backStack ->
                                    val bookId = backStack.arguments?.getString("bookId")?.toLongOrNull() ?: 0L
                                    val chapterId = backStack.arguments?.getString("chapterId")?.toLongOrNull() ?: 0L
                                    BookReaderScreen(navController, bookId, chapterId)
                                }
                                composable("book_search/{keyword}") { backStack ->
                                    val keyword = backStack.arguments?.getString("keyword") ?: ""
                                    BookSearchScreen(navController, keyword)
                                }
                                composable("profile") { ProfileScreen(navController) }
                                composable("ebook_shelf") { EbookShelfScreen(navController) }
                                composable("ebook_reader/{ebookId}?chapterId={chapterId}&query={query}",
                                    arguments = listOf(
                                        androidx.navigation.navArgument("chapterId") {
                                            type = androidx.navigation.NavType.LongType
                                            defaultValue = 0L
                                        },
                                        androidx.navigation.navArgument("query") {
                                            type = androidx.navigation.NavType.StringType
                                            defaultValue = ""
                                        }
                                    )
                                ) { backStack ->
                                    val ebookId = backStack.arguments?.getString("ebookId")?.toLongOrNull() ?: 0L
                                    val chapterId = backStack.arguments?.getLong("chapterId") ?: 0L
                                    val query = backStack.arguments?.getString("query") ?: ""
                                    EbookReaderScreen(navController, ebookId, chapterId, query)
                                }
                                composable("ebook_catalog/{ebookId}") { backStack ->
                                    val ebookId = backStack.arguments?.getString("ebookId")?.toLongOrNull() ?: 0L
                                    EbookCatalogScreen(navController, ebookId)
                                }
                                composable("ebook_search/{ebookId}?query={query}",
                                    arguments = listOf(
                                        androidx.navigation.navArgument("query") {
                                            type = androidx.navigation.NavType.StringType
                                            defaultValue = ""
                                        }
                                    )
                                ) { backStack ->
                                    val ebookId = backStack.arguments?.getString("ebookId")?.toLongOrNull() ?: 0L
                                    val query = backStack.arguments?.getString("query") ?: ""
                                    EbookSearchScreen(navController, ebookId, query)
                                }
                                composable("ebook_global_search?query={query}",
                                    arguments = listOf(
                                        androidx.navigation.navArgument("query") {
                                            type = androidx.navigation.NavType.StringType
                                            defaultValue = ""
                                        }
                                    )
                                ) { backStack ->
                                    val query = backStack.arguments?.getString("query") ?: ""
                                    EbookGlobalSearchScreen(navController, query)
                                }
                                composable("custom_notebook/{moduleId}") { backStack ->
                                    val moduleId = backStack.arguments?.getString("moduleId")?.toLongOrNull() ?: 0L
                                    CustomNotebookScreen(navController, moduleId)
                                }
                                composable(
                                    route = "notebook_edit/{itemId}?moduleId={moduleId}",
                                    arguments = listOf(
                                        androidx.navigation.navArgument("moduleId") {
                                            type = androidx.navigation.NavType.LongType
                                            defaultValue = 0L
                                        }
                                    )
                                ) { backStack ->
                                    val itemId = backStack.arguments?.getString("itemId")?.toLongOrNull() ?: 0L
                                    val moduleId = backStack.arguments?.getLong("moduleId") ?: 0L
                                    CustomNotebookEditScreen(navController, itemId, moduleId)
                                }

                                // 抽屉占位页面
                                composable("global_search") { PlaceholderScreen("全局检索", navController) }
                                composable("unit_convert") { ConvertToolScreen(navController) }
                                composable("recycle_bin") { RecycleBinScreen(navController) }
                                composable("usage_stats") { PlaceholderScreen("使用统计", navController) }
                                composable("appearance_settings") { PlaceholderScreen("外观设置", navController) }
                                composable("system_settings") { PlaceholderScreen("系统设置", navController) }
                                composable("help_feedback") { HelpFeedbackScreen(navController) }
                                composable("switch_account") { PlaceholderScreen("切换账号", navController) }
                            }
                        }
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String, navController: NavController) {
    Scaffold(
        topBar = {
            AppTopBar(
                title = title,
                onBack = { navController.popBackStack() }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            Text("$title 页面建设中", color = Color.Gray)
        }
    }
}

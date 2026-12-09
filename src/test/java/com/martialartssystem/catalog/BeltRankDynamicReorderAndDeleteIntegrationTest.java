package com.martialartssystem.catalog;

import com.martialartssystem.enums.RoleCode;
import com.martialartssystem.model.catalog.BeltRank;
import com.martialartssystem.model.catalog.MartialArt;
import com.martialartssystem.model.iam.Role;
import com.martialartssystem.model.iam.User;
import com.martialartssystem.model.iam.UserRole;
import com.martialartssystem.model.progression.UserBelt;
import com.martialartssystem.repository.catalog.BeltRankRepository;
import com.martialartssystem.repository.catalog.MartialArtRepository;
import com.martialartssystem.repository.iam.RoleRepository;
import com.martialartssystem.repository.iam.UserRepository;
import com.martialartssystem.repository.iam.UserRoleRepository;
import com.martialartssystem.repository.progression.UserBeltRepository;
import com.martialartssystem.security.CustomUserDetails;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class BeltRankDynamicReorderAndDeleteIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private MartialArtRepository martialArtRepository;

    @Autowired
    private BeltRankRepository beltRankRepository;

    @Autowired
    private UserBeltRepository userBeltRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private CustomUserDetails adminPrincipal;
    private User adminUser;
    private MartialArt art;

    @BeforeEach
    void setUp() {
        Role adminRole = roleRepository.findByCode(RoleCode.ROLE_ADMIN)
                .orElseGet(() -> roleRepository.save(new Role(RoleCode.ROLE_ADMIN, "Quản trị viên", "Admin")));
        adminUser = userRepository.save(new User("admin.belt@lacviet.vn", passwordEncoder.encode("Strong@123"), "Admin Belt"));
        userRoleRepository.save(new UserRole(adminUser, adminRole));

        art = martialArtRepository.save(new MartialArt("KARATE-DRAG", "Karate Drag Test", true));

        entityManager.flush();
        entityManager.clear();

        adminPrincipal = new CustomUserDetails(userRepository.findByIdWithRoles(adminUser.getId()).orElseThrow());
    }

    @Test
    void createReorderAndDeleteShouldMaintainDynamicContiguousLevelOrderAndProtectReferencedRanks() throws Exception {
        // 1. Tạo 3 cấp đai không cần nhập levelOrder -> tự động gán Cấp 1, 2, 3
        mockMvc.perform(post("/admin/belt-ranks")
                        .with(user(adminPrincipal))
                        .with(csrf())
                        .param("martialArtId", String.valueOf(art.getId()))
                        .param("name", "Đai Trắng")
                        .param("colorHex", "#F8FAFC")
                        .param("minSessionsRequired", "0")
                        .param("minMonthsRequired", "0"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/belt-ranks?martialArtId=" + art.getId()));

        mockMvc.perform(post("/admin/belt-ranks")
                        .with(user(adminPrincipal))
                        .with(csrf())
                        .param("martialArtId", String.valueOf(art.getId()))
                        .param("name", "Đai Vàng")
                        .param("colorHex", "#EAB308")
                        .param("minSessionsRequired", "12")
                        .param("minMonthsRequired", "2"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(post("/admin/belt-ranks")
                        .with(user(adminPrincipal))
                        .with(csrf())
                        .param("martialArtId", String.valueOf(art.getId()))
                        .param("name", "Đai Xanh")
                        .param("colorHex", "#2563EB")
                        .param("minSessionsRequired", "24")
                        .param("minMonthsRequired", "4"))
                .andExpect(status().is3xxRedirection());

        List<BeltRank> initial = beltRankRepository.findByMartialArtIdOrderByLevelOrderAsc(art.getId());
        assertThat(initial).hasSize(3);
        assertThat(initial).extracting(BeltRank::getName).containsExactly("Đai Trắng", "Đai Vàng", "Đai Xanh");
        assertThat(initial).extracting(BeltRank::getLevelOrder).containsExactly(1, 2, 3);

        Long rank1Id = initial.get(0).getId();
        Long rank2Id = initial.get(1).getId();
        Long rank3Id = initial.get(2).getId();

        // 2. Kéo Cấp 3 (Đai Xanh) lên giữa Cấp 1 (Đai Trắng) và Cấp 2 (Đai Vàng)
        // -> Đai Xanh thành Cấp 2, Đai Vàng thành Cấp 3
        mockMvc.perform(post("/admin/belt-ranks/reorder")
                        .with(user(adminPrincipal))
                        .with(csrf())
                        .param("martialArtId", String.valueOf(art.getId()))
                        .param("orderedIds", String.valueOf(rank1Id), String.valueOf(rank3Id), String.valueOf(rank2Id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"))
                .andExpect(jsonPath("$.items[0].id").value(rank1Id))
                .andExpect(jsonPath("$.items[0].levelOrder").value(1))
                .andExpect(jsonPath("$.items[1].id").value(rank3Id))
                .andExpect(jsonPath("$.items[1].levelOrder").value(2))
                .andExpect(jsonPath("$.items[2].id").value(rank2Id))
                .andExpect(jsonPath("$.items[2].levelOrder").value(3));

        entityManager.flush();
        entityManager.clear();

        List<BeltRank> afterReorder = beltRankRepository.findByMartialArtIdOrderByLevelOrderAsc(art.getId());
        assertThat(afterReorder).extracting(BeltRank::getName).containsExactly("Đai Trắng", "Đai Xanh", "Đai Vàng");
        assertThat(afterReorder).extracting(BeltRank::getLevelOrder).containsExactly(1, 2, 3);

        // 3. Xóa Cấp 2 (Đai Xanh) -> Đai Vàng tự động tụt về Cấp 2
        mockMvc.perform(post("/admin/belt-ranks/" + rank3Id + "/delete")
                        .with(user(adminPrincipal))
                        .with(csrf())
                        .param("martialArtId", String.valueOf(art.getId())))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("successMessage"));

        entityManager.flush();
        entityManager.clear();

        List<BeltRank> afterDelete = beltRankRepository.findByMartialArtIdOrderByLevelOrderAsc(art.getId());
        assertThat(afterDelete).extracting(BeltRank::getName).containsExactly("Đai Trắng", "Đai Vàng");
        assertThat(afterDelete).extracting(BeltRank::getLevelOrder).containsExactly(1, 2);

        // 4. Không cho phép xóa cấp đai đang được UserBelt tham chiếu
        User managedUser = userRepository.findById(adminUser.getId()).orElseThrow();
        BeltRank managedRank1 = beltRankRepository.findById(rank1Id).orElseThrow();
        userBeltRepository.save(new UserBelt(managedUser, managedRank1, LocalDate.now(), true));
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(post("/admin/belt-ranks/" + rank1Id + "/delete")
                        .with(user(adminPrincipal))
                        .with(csrf())
                        .param("martialArtId", String.valueOf(art.getId())))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("errorMessage"));

        assertThat(beltRankRepository.findById(rank1Id)).isPresent();

        // 5. Trang GET /admin/belt-ranks render sạch với drag-and-drop & nút xóa
        mockMvc.perform(get("/admin/belt-ranks")
                        .param("martialArtId", String.valueOf(art.getId()))
                        .with(user(adminPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("data-belt-reorder-table")))
                .andExpect(content().string(containsString("Đai Vàng")));
    }
}

package com.monsterclient;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ItemTransformVec3f;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IRegistry;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.util.vector.Vector3f;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * View Model: encolhe os itens na mão (só em primeira pessoa).
 */
public class ViewModel {

    @SubscribeEvent
    public void onBake(ModelBakeEvent event) {
        try {
            IRegistry<ModelResourceLocation, IBakedModel> reg = event.modelRegistry;
            // O método de enumeração não faz parte da interface IRegistry em todas
            // as mappings 1.8.9; usamos reflexão para manter compatibilidade.
            Method getKeys = reg.getClass().getMethod("getKeys");
            Object result = getKeys.invoke(reg);
            if (!(result instanceof Iterable)) return;

            List<ModelResourceLocation> keys = new ArrayList<ModelResourceLocation>();
            for (Object key : (Iterable<?>) result) {
                if (key instanceof ModelResourceLocation) {
                    keys.add((ModelResourceLocation) key);
                }
            }

            for (ModelResourceLocation key : keys) {
                if (!"inventory".equals(key.getVariant())) continue;
                IBakedModel model = reg.getObject(key);
                if (model == null || model instanceof ScaledModel) continue;
                reg.putObject(key, new ScaledModel(model));
            }
        } catch (Throwable t) {
            Diag.model(t);
        }
    }

    public static class ScaledModel implements IBakedModel {
        private final IBakedModel base;
        private ItemCameraTransforms baseTransforms;
        private ItemCameraTransforms cached;
        private float cachedScale = -1f;

        public ScaledModel(IBakedModel base) {
            this.base = base;
        }

        @Override
        public List<BakedQuad> getFaceQuads(EnumFacing facing) { return base.getFaceQuads(facing); }

        @Override
        public List<BakedQuad> getGeneralQuads() { return base.getGeneralQuads(); }

        @Override
        public boolean isAmbientOcclusion() { return base.isAmbientOcclusion(); }

        @Override
        public boolean isGui3d() { return base.isGui3d(); }

        @Override
        public boolean isBuiltInRenderer() { return base.isBuiltInRenderer(); }

        @Override
        public TextureAtlasSprite getParticleTexture() { return base.getParticleTexture(); }

        @Override
        public ItemCameraTransforms getItemCameraTransforms() {
            ItemCameraTransforms t = base.getItemCameraTransforms();
            float f = Settings.viewModelEnabled ? Settings.viewModelScale : 1f;
            if (f >= 0.999f) return t;
            if (cached == null || f != cachedScale || t != baseTransforms) {
                ItemTransformVec3f fp = t.firstPerson;
                ItemTransformVec3f scaled = new ItemTransformVec3f(fp.rotation, fp.translation,
                        new Vector3f(fp.scale.x * f, fp.scale.y * f, fp.scale.z * f));
                cached = new ItemCameraTransforms(t.thirdPerson, scaled, t.head, t.gui, t.ground, t.fixed);
                cachedScale = f;
                baseTransforms = t;
            }
            return cached;
        }
    }
}

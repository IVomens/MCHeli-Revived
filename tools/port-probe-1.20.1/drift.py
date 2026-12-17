"""Groups the javac errors of the 1.20.1 port probe into API-drift families (docs/PORT_1_20_1.md).

Usage: python3 tools/port-probe-1.20.1/drift.py probe.log [family-prefix|all]
Prints, per family, the error and file counts and the files with the most errors; with a family prefix
(or "all") also every error of that family.
"""
import collections
import os
import re
import sys

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
HEADER = re.compile(r'^\s*(\S+?\.java):(\d+): error: (.*)$')

RULES = [
 ('access-transformer (probe only: AT not applied)', r'has (protected|private) access'),
 ('entity lerp API', r'lerpTo|lerpTarget'),
 ('saved data / block entities NBT (HolderLookup.Provider)', r'SavedData|saveAdditional|loadAdditional|saveWithoutMetadata|getUpdateTag'),
 ('resourcelocation', r'fromNamespaceAndPath|withDefaultNamespace|symbol:\s+method parse\(String\)|ResourceLocation\.STREAM_CODEC|location: class ResourceLocation'),
 ('networking: StreamCodec/payloads', r'StreamCodec|ByteBufCodecs|RegistryFriendlyByteBuf|CustomPacketPayload|network\.codec|protocol\.common|STREAM_CODEC|VarInt|VarLong|PayloadSpec|ProtocolInfo|GameProtocols|CommonListenerCookie|ClientboundProjectilePowerPacket|ClientInformation|PacketSendListener|Connection\.send|ServerEntity|class Type \| Message|IEntityWithComplexSpawn'),
 ('item data components vs NBT', r'getUseDuration|postHurtEnemy|isCorrectToolForDrops|registryAccess|DataComponents|CustomData|core\.component|item\.component|isSameItemSameComponents|ItemAttributeModifiers|EquipmentSlotGroup|TooltipContext|appendHoverText|hurtAndBreak|ItemStack\.parse|method parse\(Provider|save\(registries|ItemStack cannot be applied|method save in class ItemStack|ABSOLUTE_MAX_STACK_SIZE|getMaxStackSize|getDefaultAttributeModifiers|Item\.Properties|Provider'),
 ('entity: synched data, attributes, dimensions, passengers, damage', r'SynchedEntityData|defineSynchedData|getRandom\(\)|igniteForSeconds|EntityDimensions|getPassengerAttachmentPoint|getVehicleAttachmentPoint|positionRider|Attachment|EXPLOSION_KNOCKBACK|Attributes|DamageSources|DamageSource|canInteractWithEntity|Explosion\(|ExplosionDamageCalculator|onExplosionHit|getDefaultGravity|applyGravity|isAffectedByFluids|lerpTo|getDismountLocation|ParachuteEntity is not abstract|Entity is not abstract|rideTick|addAdditionalSaveData|teleportTo|changeDimension|DimensionTransition|onAboveBubbleCol|getMyRidingOffset|ridingOffset|interact\(|hurt\(|closeContainer|Projectile|ownedBy|shouldRender|getPickResult|kill\(|getBoundingBoxForCulling|LivingEntity'),
 ('rendering: vertex consumer / tesselator / mesh', r'addVertex|setColor|setUv|setNormal|setLight|setOverlay|Tesselator|BufferBuilder|MeshData|BufferUploader|buildOrThrow|elementsToFill|vertexPointer|VertexConsumer|DefaultedVertexConsumer|VertexFormat|BufferVertexConsumer|ByteBufferBuilder|endVertex|RenderedBuffer'),
 ('rendering: RenderType/shaders/RenderSystem/matrices', r'RenderType|RenderStateShard|ShaderInstance|RenderSystem|Matrix4fStack|getModelViewStack|Lighting|PoseStack|ShaderProgram|CoreShader|setShader|GameRenderer|LevelRenderer|renderLevel|RenderTarget|PostChain|Camera|Frustum|EntityRenderer|ModelPart|ItemRenderer|BakedModel|ItemOverrides|ClientLevel|BlockEntityWithoutLevelRenderer|ModelResourceLocation|getModel|render\(|DeltaTracker|getTimer|partialTick|getFrameTime|getGameTimeDeltaPartialTick|Timer'),
 ('GUI: GuiGraphics/screens/widgets', r'GuiGraphics|renderBackground|mouseScrolled|getRight|getBottom|setX|getX\(\)|clampScrollAmount|AbstractWidget|Button|Screen|EditBox|AbstractSelectionList|AbstractContainerScreen|ContainerEventHandler|LayeredDraw|Gui\b|renderTooltip|blit|drawString|Font|Tooltip|ObjectSelectionList|scroll'),
 ('recipes and menus', r'RecipeHolder|CraftingInput|CustomRecipe|ShapelessRecipe|ShapedRecipe|RecipeSerializer|Recipe<|RecipeInput|RecipeType|RecipeManager|assemble|AbstractContainerMenu|MenuType|getResultItem|CraftingContainer|matches\(|RecipeBook|SmithingRecipe|Ingredient'),
 ('packs/resources/datapacks', r'PackLocationInfo|PackSelectionConfig|Pack\.|class Metadata \| Pack|PackResources|PackMetadataSection|PackSource|RepositorySource|PackType|MemoryPackResources|ResourceManager|open\(PackLocationInfo|Pack\b|KnownPack|FeatureFlag'),
 ('blocks/block entities/levels', r'BlockSource|useWithoutItem|useItemOn|onRemove|BlockEntity|saveAdditional|saveWithoutMetadata|loadAdditional|getRenderShape|useShapeForLightOcclusion|MapCodec|codec\(\)|BlockBehaviour|BlockState|SavedData|Factory \| SavedData|ChunkMap|ServerLevel|Level\b|getChunk|LevelChunk|DispenseItemBehavior|DispenserBlock'),
 ('codecs/JSON/registries/holders', r'Holder|Registry|Registries|ResourceKey|JsonObject|isEmpty\(\) \| JsonObject|getHolder|BuiltInRegistries|MapCodec|Codec|DataResult|value\(\) \| SoundEvent|SoundEvent|ComponentSerialization|lookup'),
 ('particles', r'Particle|ColorParticleOption|ParticleOptions|ParticleType'),
 ('commands/scoreboard/advancements', r'Command|ComponentArgument|SimpleCriterionTrigger|SimpleInstance|Criterion|Advancement|DisplaySlot|ScoreHolder|Scoreboard|Objective|textComponent'),
 ('game test framework', r'GameTest|GameTestHelper|GameTestInfo|MockPlayer|TestFunction|StructureUtils'),
]



def parse(log):
    cut = log.find('What went wrong')  # Gradle repeats the compiler output in the failure message
    if cut > 0:
        log = log[:cut]
    errors, current = [], None
    for line in log.splitlines():
        m = HEADER.match(line)
        if m:
            path = os.path.relpath(m.group(1), ROOT) if os.path.isabs(m.group(1)) else m.group(1)
            current = {'file': path, 'line': int(m.group(2)), 'msg': m.group(3), 'extra': []}
            errors.append(current)
        elif current is not None and len(current['extra']) < 8:
            current['extra'].append(line.strip())
    return errors


def source(path, line, cache={}):
    if path not in cache:
        try:
            with open(os.path.join(ROOT, path), encoding='utf-8') as f:
                cache[path] = f.read().splitlines()
        except OSError:
            cache[path] = []
    return ' '.join(cache[path][line - 1:line + 2])


def main():
    with open(sys.argv[1], encoding='utf-8', errors='replace') as f:
        errors = parse(f.read())
    show = sys.argv[2] if len(sys.argv) > 2 else None
    families = collections.defaultdict(list)
    for e in errors:
        e['ev'] = ' | '.join([e['msg'], ' '.join(e['extra']), source(e['file'], e['line']), e['file']])
        name = next((n for n, rx in RULES if re.search(rx, e['ev'])), 'other')
        families[name].append(e)
    print(f"{len(errors)} errors in {len({e['file'] for e in errors})} files")
    for name, errs in sorted(families.items(), key=lambda kv: -len(kv[1])):
        files = collections.Counter(e['file'] for e in errs)
        top = ', '.join(f"{os.path.basename(p)[:-5]} {n}" for p, n in files.most_common(8))
        print(f"{len(errs):5d} errors {len(files):4d} files  {name}: {top}")
        if show and (show == 'all' or name.startswith(show)):
            for e in errs:
                print('      ', e['file'], e['line'], e['ev'][:200])


if __name__ == '__main__':
    main()

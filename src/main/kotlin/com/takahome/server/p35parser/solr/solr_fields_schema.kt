package com.takahome.server.p35parser.solr


val solrVideoFieldsSchema by lazy {

    /*
    不需要创建id field
    应该是自动已经创建了。


    保存schema内容的object
    {
        id=_schema_info
        chash=0
        title=hash-md5-str
    }

     */

    """
    
{
"name": "chash",
"type": "plong",
"required":true,
"stored": true,
"indexed": true,
"docValues": true,
"multiValued": false
},    

{
"name": "title",
"type": "text_general",
"required":false,
"stored": true,
"indexed": true,
"multiValued": false
},

{
"name": "note",
"type": "text_general",
"required":false,
"stored": true,
"indexed": true,
"multiValued": false
},

{
"name": "chan",
"type": "text_general",
"required":false,
"stored": true,
"indexed": true,
"multiValued": false
},

{
"name":"chanid",
"type":"string",
"required":false,
"indexed":true,
"stored":true,
"multiValued":false,
},

{
"name": "star",
"type": "pint",
"required":false,
"stored": true,
"indexed": true,
"multiValued": false
},

{
"name": "content",
"type": "text_general",
"required":false,
"stored": true,
"indexed": true,
"multiValued": false
},

{
"name": "dd",
"type": "pint",
"required":false,
"stored": true,
"indexed": true,
"docValues": true,
"multiValued": false
},

{
"name": "ud",
"type": "pint",
"required":false,
"stored": true,
"indexed": true,
"docValues": true,
"multiValued": false
},

{
"name": "duration",
"type": "pint",
"required":false,
"stored": true,
"indexed": true,
"docValues": true,
"multiValued": false
},

{
"name": "score",
"type": "pint",
"required":false,
"stored": true,
"indexed": true,
"docValues": true,
"multiValued": false
},

{
"name": "likec",
"type": "plong",
"required":false,
"stored": true,
"indexed": true,
"docValues": true,
"multiValued": false
},

{
"name": "metaJson",
"type": "string",
"required":false,
"stored": true,
"indexed": false,
"docValues": false,
"multiValued": false
},


{
"name": "tag",
"type": "string",
"required":false,
"stored": true,
"indexed": true,
"multiValued": true
}    
    
    
""".trimIndent().trim()
}